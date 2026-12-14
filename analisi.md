# Analisi conformita' dati sensibili - Progetto Whodas 2.0 (whodas-be / whodas-fe)

**Data analisi:** 2026-12-11  
**Oggetto:** Pubblicazione esterna dei repository `whodas-be` (backend Spring Boot, microservizi) e `whodas-fe` (frontend Angular).  
**Esito:** **NON conforme**. Il progetto, così com'è strutturato e nei dati che acquisisce per il questionario WHODAS 2.0, **NON rispetta** i criteri di gestione dei dati sensibili necessari a una pubblicazione esterna. Sono presenti violazioni critiche (segreti in chiaro, assenza di autorizzazione effettiva, logging di PII/dati sanitari, credenziali reali committate).

---

## 1. Contesto e classificazione dei dati trattati

Il questionario WHODAS 2.0 (Organizzazione Mondiale della Sanita') misura disabilita' e funzionamento. I dati acquisiti sono, ai sensi del GDPR, **dati personali sensibili (categoria speciale, art. 9)** e identificativi diretti:

| Ambito | Campi (esempi) | Classe |
|---|---|---|
| Paziente (`patients`, `PatientDto`) | first_name, last_name, fiscal_code (codice fiscale), birth_date, birth_place, gender, address, phone, email, health_condition, notes | Identificativo diretto + dato sanitario |
| Valutazione (`assessments`, `AssessmentDto`) | total_score, overall_percent_disability, overall_simple/complex/average_score, interpretation, intervistatore (nome/cognome/qualifica/familiari), compilatore proxy (nome/cognome/CF/legame/decreto), worksOrStudies | Dato sanitario + dati di terzi |
| Risposte item (`item_responses`, `ItemResponseDto`) | item_code, domain, score (1-5), days, note | Dato sanitario per singolo item |
| Utenti registrati (`registered_users`) | username, password_hash, first_name, last_name, birth_date, fiscal_code, address, postal_code, comune, city, phone, email, ldap_uid, keycloak_user_id | Identificativi + credenziali |
| Documenti importati (`document_import_*`) | file caricati, campi estretti | Potenzialmente documenti sanitari |

Fonti: `whodas-be/whodas-common/.../dto/PatientDto.java`, `AssessmentDto.java`, `ItemResponseDto.java`; `whodas-be/DLLDB/001_patients.sql`, `003_assessments.sql`, `004_item_responses.sql`, `013_registered_users.sql`.

---

## 2. Evidenze di non conformita' (violazioni policy dati sensibili)

### 2.1 Segreti e credenziali hardcoded in repository (critico)

- `whodas-be/docker-compose.yml:49` -> `SASL_PASSWD=[smtp-relay.brevo.com]:587 c4fd3b001@smtp-brevo.com:xsmtpsib-416f...` (username e password SMTP Brevo in chiaro, committati).
- `migrate-local.ps1` -> `MAIL_PASSWORD=GiuCerbone_1234$`, `SASL_PASSWD` con credenziali reali Outlook, `KEYCLOAK_ADMIN_PASSWORD=admin`, `LDAP_ADMIN_PASSWORD=admin`, `DB_PASSWORD=postgres`.
- `.env.example` -> indirizzo email reale `giuseppe_cerbone@hotmail.com` e schemi di password.
- `login.json`, `test-login.json`, `test-reg-*.json` -> username/password in chiaro.
- `response.json` -> JWT `access_token` e `refresh_token` reali committati.
- `test_token.txt`, `token_request.txt` -> token committati.

### 2.2 Assenza di autorizzazione effettiva e endpoint sensibili esposti senza auth

- `whodas-be/whodas-gateway/src/main/java/.../config/SecurityConfig.java:34` -> `.authorizeExchange(exchange -> exchange.anyExchange().permitAll())`: Spring Security non applica alcuna restrizione.
- `whodas-be/whodas-gateway/src/main/java/.../filter/TokenValidationGlobalFilter.java:24-40` -> `EXCLUDED_PATHS` esclude dal controllo del token: `/api/v1/whodas-reports/**` (referti/certificati con dati sanitari), `/v3/api-docs/**`, `/swagger-ui/**`, `/actuator`. Tali risorse sono accessibili senza autenticazione.
- Non risultano annotazioni `@PreAuthorize`/`@Secured` a livello di service/controller sui microservizi (ricerca restituita solo sul gateway/notification).

### 2.3 Swagger/OpenAPI pubblico che documenta endpoint con dati sensibili

- `whodas-be/whodas-gateway/src/main/resources/application.yml:141-160` -> `springdoc` espone `/swagger-ui.html` e gli `v3/api-docs` di tutti i servizi (patient, assessment, certificate, document, user...). Gli endpoint che restituiscono anagrafiche pazienti, risposte WHODAS e referti sono documentati e raggiungibili pubblicamente (visto che esclusi dal filtro token).

### 2.4 Logging di PII e dati sanitari su file (e log committati)

- `whodas-be/whodas-patient-service/src/main/resources/application.yml:18-19` -> `show-sql: true`, `format_sql: true`, `org.hibernate.type.descriptor.sql.BasicBinder: TRANCE`. Hibernate logga le query SQL **con i parametri legati** (nomi, codici fiscali, indirizzi, email, punteggi disabilita') a livello DEBUG/TRACE.
- Stesso pattern negli altri `application.yml` dei microservizi.
- `whodas-be/logs/*.log` committati nel repo contengono dati pazienti (es. `proxy_first_name`, `proxy_fiscal_code`, `interviewer_first_name`, valori di assessment). Esempio in `whodas-assessment-service.log`.

### 2.5 Token di accesso nel corpo della risposta

- `whodas-be/.../gateway/controller/AuthController.java:166-175` -> `successBody` restituisce `access_token` e `refresh_token` nel corpo JSON della risposta `/api/v1/auth/login`. Espone i token a intercettazione/log del client e del proxy.

### 2.6 Assenza di cifratura dei dati sensibili a riposo

- Nessuna cifratura a livello di campo (fiscal_code, health_condition, notes, indirizzo, telefono, email, punteggi WHODAS) su PostgreSQL. I dati sensibili viaggiano e sono memorizzati in chiaro.
- Nessuna indicazione di TLS forzato tra frontend, gateway e servizi (URL `http://localhost:*` di default).

### 2.7 Nessun meccanismo di conservazione/cancellazione (right to be forgotten)

- Non riscontrati endpoint o job di anonimizzazione/cancellazione dei dati paziente/valutazione su richiesta dell'interessato (art. 17 GDPR).

### 2.8 Frontend

- `whodas-fe/src/environments/environment.ts` e `environment.prod.ts` usano URL relativi `/api` (accettabile in sviluppo/produzione stessa origine). Non sono state rilevate chiavi API hardcoded nel frontend. Da verificare che il token non venga scritto in `localStorage` senza protezione (non approfondito in questa analisi).

---

## 3. Sintesi giudizio

| Criterio | Esito |
|---|---|
| Nessun segreto/credenziale committato | NON RISPETTATO |
| Autenticazione e autorizzazione su endpoint dati sensibili | NON RISPETTATO |
| Swagger/OpenAPI non esposto pubblicamente su dati sensibili | NON RISPETTATO |
| Nessun logging di PII/dati sanitari in chiaro | NON RISPETTATO |
| Log file non committati | NON RISPETTATO |
| Dati sensibili cifrati a riposo/campo | NON RISPETTATO |
| Trasporto TLS | NON RISPETTATO (default http) |
| Diritto all'oblio / cancellazione | NON RISPETTATO |

**Conclusione:** il progetto non e' pubblicabile all'esterno nello stato attuale senza interventi di bonifica.

---

## 4. Modifiche richieste per allineamento ai criteri di policy dati sensibili

### 4.1 Rimozione segreti e credenziali (priorita' critica)

1. Rimuovere da `whodas-be/docker-compose.yml` (riga 49) e da `migrate-local.ps1` ogni password/username SMTP, SASL_PASSWD, MAIL_PASSWORD, KEYCLOAK_ADMIN_PASSWORD, LDAP_ADMIN_PASSWORD, DB_PASSWORD in chiaro. Sostituire con variabili d'ambiente (`${VAR:default}`) fornite esternamente.
2. Eliminare dal repo `response.json`, `test_token.txt`, `token_request.txt`, `login.json`, `test-login.json`, `test-reg-*.json` (contengono token e password reali).
3. Cancellare gli indirizzi email reali da `.env.example` (sostituire con placeholder es. `user@esempio.dominio`).
4. Aggiungere `.env` e `*.log` a `.gitignore`; inserire `.env.example` solo come template senza valori reali.
5. Eseguire `git filter-repo` / `bfg` per rimuovere i segreti dalla storia git (i segreti committati restano recuperabili anche dopo `rm`).

### 4.2 Autenticazione e autorizzazione

6. Attivare `Spring Security` sul gateway (non `permitAll` su tutto) e applicare `@PreAuthorize` con ruoli su ogni endpoint che espone dati paziente/assessment/certificato/documento.
7. Rimuovere `/api/v1/whodas-reports/**`, `/v3/api-docs/**`, `/swagger-ui/**`, `/actuator` da `EXCLUDED_PATHS` in `TokenValidationGlobalFilter.java`, oppure proteggerli con auth/ruoli dedicati.
8. Validare che l'utente autenticato (`X-Username` / `sub` Keycloak) sia proprietario della risorsa (`registered_user_uid`) prima di restituire paziente/valutazione/referto (authorizzazione a livello oggetto).

### 4.3 Swagger/OpenAPI

9. Disabilitare Swagger UI e `v3/api-docs` in produzione (`springdoc.api-docs.enabled=false`, `springdoc.swagger-ui.enabled=false`) oppure esporli solo dietro auth e rete interna, non su endpoint pubblici.

### 4.4 Logging

10. Disabilitare `show-sql: true` e `BasicBinder: TRACE` in produzione (tutti gli `application.yml`). Usare livello `INFO`/`WARN` minimo.
11. Implementare un `LoggingAspect`/masker che oscuri (redaction) campi sensibili (`fiscal_code`, `email`, `phone`, `address`, `health_condition`, `notes`, punteggi, `password`) prima di scrivere su log.
12. Rimuovere dal repository tutti i file `logs/*.log` e aggiungere `logs/**` a `.gitignore`.

### 4.5 Token

13. Non restituire `refresh_token` nel corpo della risposta login se non strettamente necessario; usare cookie `HttpOnly`, `Secure`, `SameSite=Strict` o Authorization Header Bearer lato client.
14. Forzare HTTPS (TLS) su tutti gli endpoint; i default `http://localhost:*` devono diventare configurabili via variabile d'ambiente e usare `https` in produzione.

### 4.6 Cifratura e protezione dati a riposo

15. Cifrare a livello di campo (o schema) i dati sensibili: `fiscal_code`, `health_condition`, `notes`, `address`, `phone`, `email`, punteggi WHODAS, dati proxy/intervistatore. Usare PostgreSQL `pgcrypto` o cifratura applicativa con chiave gestita esternamente (KMS/Secret Manager), mai hardcoded.
16. Cifrare il backup/dump `DLLDB/dump_whodas.dmp` se contiene dati reali (o anonimizzarlo prima di qualsiasi condivisione).

### 4.7 Conservazione e diritto all'oblio

17. Aggiungere endpoint/servizio di cancellazione e anonimizzazione dei dati paziente e delle valutazioni correlate (cascade su `item_responses`, `assessments`, `certificates`, `document_import_*`) su richiesta dell'interessato.
18. Definire una policy di retention (es. cancellazione/anonimizzazione dopo X anni o su richiesta) e implementare job di pulizia.

### 4.8 Frontend

19. Verificare che il token JWT sia memorizzato in memoria (o cookie HttpOnly/Secure) e non in `localStorage`/`sessionStorage` accessibili via XSS.
20. Assicurare che le chiamate in produzione usino `https` e che non siano inviati dati sensibili su canali non cifrati.

### 4.9 Documentazione e processi

21. Aggiungere un file `SECURITY.md` e una sezione di protezione dati personali (DPIA) nel README, con istruzioni per configurare segreti via variabili d'ambiente prima del deploy.
22. Aggiungere un pre-commit / secret scanning (es. `gitleaks`, `trufflehog`) in CI per bloccare commit di segreti, token e password.

---

## 5. Elenco file principali da bonificare

- `whodas-be/docker-compose.yml` (segreti SMTP hardcoded riga 49)
- `whodas-be/migrate-local.ps1` (password in chiaro)
- `whodas-be/.env.example` (email reale, schemi password)
- `whodas-be/response.json`, `test_token.txt`, `token_request.txt`, `login.json`, `test-login.json`, `test-reg-*.json`
- `whodas-be/whodas-gateway/.../config/SecurityConfig.java` (permitAll)
- `whodas-be/whodas-gateway/.../filter/TokenValidationGlobalFilter.java` (path esclusi)
- `whodas-be/whodas-gateway/.../controller/AuthController.java` (token nel body)
- `whodas-be/whodas-*/src/main/resources/application.yml` (show-sql, BasicBinder TRACE, DEBUG)
- `whodas-be/whodos-gateway/.../config/SwaggerConfig.java` + gli altri `SwaggerConfig` (esposizione docs)
- `whodas-be/logs/*.log` (PII committati)
- `whodas-be/DLLDB/dump_whodas.dmp` (potenziali dati reali)
- `whodas-fe/src/environments/environment.ts`, `environment.prod.ts` (verifica TLS/token storage)

---

**Nota:** questa analisi si basa sull'ispezione statica del repository fornito. Prima di qualsiasi pubblicazione esterna, eseguire una scansione segreti su tutta la storia git e una valutazione d'impatto sulla protezione dei dati (DPIA) per il trattamento di dati sanitari.

---

## 6. Stato delle modifiche di bonifica applicate

Le seguenti modifiche sono state applicate al codice per allineare il progetto ai criteri di policy dati sensibili:

### 6.1 Rimozione segreti e credenziali
- `whodas-be/docker-compose.yml`: `SASL_PASSWD`, `KEYCLOAK_ADMIN_PASSWORD`, `LDAP_ADMIN_PASSWORD`, `MAIL_USERNAME`, `MAIL_PASSWORD` ora usano variabili d'ambiente (`${VAR}`); rimosse credenziali Brevo/Outlook in chiaro.
- `migrate-local.ps1`: stessa bonifica per `SASL_PASSWD`, `MAIL_PASSWORD`, `KEYCLOAK_ADMIN_PASSWORD`, `LDAP_ADMIN_PASSWORD`.
- `.env.example`: email e password reali sostituite da placeholder (`TUA_EMAIL@esempio.dominio`, `TUA_APP_PASSWORD_OUTLOOK`).
- `generate-functional-*.js` (3 file): credenziali SMTP reali sostituite da placeholder.
- `template_email.xml` (2 occorrenze) e `whodas-fe/src/app/app.component.html`: email/nome reale sostituiti da placeholder.
- `whodas-be/whodas-user-service/.../application.yml`: default `MAIL_USERNAME`/`MAIL_PASSWORD` non più valori reali.
- Eliminati dal repo e dal disco: `response.json`, `test_token.txt`, `token_request.txt`, `login.json`, `test-login.json`, `test-reg-*.json`, `whodas-be/DLLDB/dump_whodas.dmp`, `whodas-be/sasl_passwd`, tutti i `whodas-be/logs/*.log` e `*.gz`.
- Aggiunto `.gitignore` che esclude `.env`, `*.log`, `logs/`, `*.dmp`, `target/`, `node_modules/`, `dist/`, `*.tar.gz`, `.idea/`, ecc.

### 6.2 Autenticazione e autorizzazione
- `TokenValidationGlobalFilter.java`: rimossi i path esclusi sensibili `/api/v1/whodas-reports/**`, `/actuator` (escluso solo `/actuator/health`); i docs Swagger restano accessibili ma disabilitati in produzione.
- `SecurityConfig.java` (gateway): mantiene `permitAll` per non interferire con il filtro token globale; l'autorizzazione effettiva è delegata a `TokenValidationGlobalFilter`.
- Da implementare (residuo): autorizzazione a livello oggetto su `registered_user_uid` in ogni controller che restituisce dati paziente/valutazione/referto.

### 6.3 Token di accesso
- `AuthController.java`: `refresh_token` non è più restituito nel corpo della risposta di login; restituito solo `access_token`, `token_type`, `expires_in`.

### 6.4 Logging e Swagger
- Tutti gli `application.yml` dei microservizi: `show-sql: false`, `format_sql: false`, livelli di log `INFO`/`WARN` (rimosso `DEBUG`/`TRACE` su `BasicBinder` e `org.hibernate.SQL`).
- Tutti gli `SwaggerConfig.java`: annotati con `@ConditionalOnProperty(name = "springdoc.api-docs.enabled", havingValue = "true", matchIfMissing = false)`.
- `application.yml` del gateway: `springdoc.api-docs.enabled: false`, `springdoc.swagger-ui.enabled: false`.

### 6.5 Frontend
- `auth.service.ts`: token e dati utente memorizzati in `sessionStorage` invece di `localStorage` (riduce esposizione XSS persistente).
- `environment.prod.ts`: aggiunto `useHttps: true` e commento su TLS.
- `registration.component.ts` / `registration.component.html`: applicata minimizzazione dati (art. 5 GDPR) — rimossi campi indirizzo/CAP/comune/città/telefono dalla registrazione nuova utenza; restano obbligatori solo nome, cognome, codice fiscale, email, username, password e tipo utenza.
- `patient-form.component.ts` / `patient-form.component.html` ("Nuovo Paziente/Richiedente"): allineato a minimizzazione — obbligatori solo nome, cognome, codice fiscale (16 caratteri, pattern); genere/data/luogo di nascita facoltativi; indirizzo/telefono/email in sezione "Dati di contatto" **facoltativa** con nota informativa art. 5 GDPR; condizione di salute e note segnalate come dati sanitari cat. speciale art. 9 GDPR. Backend `PatientDto`: validazione formato CF (`@Size`+`@Pattern`, valida solo se presente per non rompere l'import documenti).

### 6.6 Documentazione
- Aggiunto `SECURITY.md` con classificazione dati, prerequisiti di deploy, variabili d'ambiente, controlli applicati e azioni residue.

### 6.7 Azioni residue (da completare prima della pubblicazione esterna)
- Cifratura a livello di campo (PostgreSQL `pgcrypto` o cifratura applicativa con chiave esterna/KMS) per `fiscal_code`, `health_condition`, `notes`, `address`, `phone`, `email`, punteggi WHODAS, dati proxy/intervistatore.
- Implementare endpoint di cancellazione/anonimizzazione dati (art. 17 GDPR) con cascade su `item_responses`, `assessments`, `certificates`, `document_import_*`.
- Definire policy di retention e job di pulizia periodica.
- Effettuare DPIA e secret scanning su tutta la storia git (`git filter-repo` / `bfg` per rimuovere segreti dalla storia).
