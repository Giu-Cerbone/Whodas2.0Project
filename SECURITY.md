# WHODAS 2.0 - Sicurezza e Protezione Dati Personali

## 1. Classificazione dei dati

Il questionario WHODAS 2.0 acquisisce **dati personali sensibili (categoria speciale, art. 9 GDPR)**:
- anagrafica paziente (nome, cognome, codice fiscale, data/luogo di nascita, indirizzo, telefono, email);
- condizione di salute e note cliniche;
- risposte item WHODAS (punteggi 1-5, giorni, note) e punteggi di disabilita complessivi;
- dati di compilatori proxy / intervistatori (nome, cognome, CF, legame, decreto di nomina);
- credenziali di accesso (username, password hash) e token JWT.

## 2. Prerequisiti prima di ogni publish / deploy esterno

1. Copiare `.env.example` in `.env` e valorizzare **tutte** le variabili con segreti forti generati esternamente:
   - `DB_PASSWORD`, `KC_DB_PASSWORD`, `KC_ADMIN_PASS`, `LDAP_ADMIN_PASSWORD`
   - `MAIL_PASSWORD`, `MAIL_USERNAME`, `SASL_PASSWD`
   - `KEYCLOAK_ADMIN_PASSWORD`
2. Non committare mai `.env`, `sasl_passwd`, `*.log`, `*.dmp`, file JSON di test con password/token reali.
3. Eseguire secret scanning sulla storia git (`gitleaks` / `trufflehog`) prima di pubblicare.
4. Forzare HTTPS (TLS 1.2+) su tutti gli endpoint; i default `http://localhost:*` sono solo per sviluppo locale.
5. Disabilitare Swagger/OpenAPI in produzione (`springdoc.api-docs.enabled=false`, `springdoc.swagger-ui.enabled=false`).

## 3. Variabili d'ambiente richieste (`.env`)

```
DB_USERNAME=whodas
DB_PASSWORD=<forte_generato>
DB_NAME=whodas

KC_DB_USERNAME=keycloak
KC_DB_PASSWORD=<forte_generato>
KC_DB_NAME=keycloak

KC_ADMIN_USER=admin
KC_ADMIN_PASS=<forte_generato>

LDAP_ADMIN_PASSWORD=<forte_generato>

MAIL_HOST=smtp-mail.outlook.com
MAIL_PORT=587
MAIL_USERNAME=TUA_EMAIL@esempio.dominio
MAIL_PASSWORD=<app_password_outlook>

SASL_PASSWD=[smtp-relay]:587 <user>:<app_password>

APP_FRONTEND_URL=https://tuo-dominio
KEYCLOAK_BASE_URL=https://tuo-dominio:8180
```

## 4. Controlli applicati al codice

| Area | Controllo | File |
|---|---|---|
| Segreti | Rimossi hardcoded; tutto via variabili d'ambiente | `docker-compose.yml`, `migrate-local.ps1`, `.env.example`, `application.yml` |
| Autenticazione | Gateway richiede token su tutti i path eccetto auth/registration/health/docs disabilitati | `TokenValidationGlobalFilter.java`, `SecurityConfig.java` |
| Autorizzazione a oggetto | Da implementare: verificare `registered_user_uid` proprietario prima di restituire paziente/assessment/referto | Tutti i controller REST |
| Token | `refresh_token` non restituito nel body di login | `AuthController.java` |
| Logging PII | `show-sql=false`, livello `WARN`, nessun `TRACE` su binder | Tutti gli `application.yml` |
| Log file | Esclusi da git e da `.gitignore` | `.gitignore`, `whodas-be/logs/` rimossi |
| Swagger | Disabilitato in produzione via `@ConditionalOnProperty` | `SwaggerConfig.java` (tutti i servizi) |
| Frontend token | `sessionStorage` invece di `localStorage`; `useHttps: true` in prod | `auth.service.ts`, `environment.prod.ts` |
| Dati sensibili a riposo | Da implementare: cifratura campo `fiscal_code`, `health_condition`, punteggi, ecc. | Schema `DLLDB/*.sql`, entità JPA |
| Diritto all'oblio | Da implementare: endpoint/cancellazione e anonimizzazione dati paziente | Nuovo service/controller |
| Minimizzazione registrazione | Form utenza ridotto a nome, cognome, codice fiscale, email, username, password, tipo utenza. Residenza (indirizzo/CAP/comune/città) e telefono rimossi dalla fase di registrazione (principio minimizzazione art. 5 GDPR). Campi rimasti nullable nel DB ma non più raccolti. | `registration.component.ts`, `registration.component.html`, `RegistrationRequest.java`, `RegistrationService.java` |
| Minimizzazione paziente | Form "Nuovo Paziente/Richiedente": obbligatori solo nome, cognome, CF (pattern 16). Contatti (indirizzo/telefono/email) facoltativi con nota art. 5; condizione salute/note avvisati come dati art. 9. Backend: CF `@Size`+`@Pattern` solo se presente (compat. import). | `patient-form.component.ts`, `patient-form.component.html`, `PatientDto.java` |

## 5. Azioni residue (da completare)

- Implementare autorizzazione a livello oggetto (`registered_user_uid`) su ogni endpoint che restituisce dati paziente/valutazione.
- Implementare cifratura a livello di campo (PostgreSQL `pgcrypto` o cifratura applicativa con chiave esterna/KMS) per `fiscal_code`, `health_condition`, `notes`, `address`, `phone`, `email`, punteggi WHODAS, dati proxy/intervistatore.
- Implementare endpoint di cancellazione/anonimizzazione dati (art. 17 GDPR) con cascade su `item_responses`, `assessments`, `certificates`, `document_import_*`.
- Definire policy di retention e job di pulizia periodica.
- Effettuare DPIA (Valutazione d'impatto sulla protezione dei dati) prima di qualsiasi trattamento su dati sanitari reali.

## 6. Contatti

Segnalare problemi di sicurezza tramite https://github.com/Kilo-Org/kilocode/issues
