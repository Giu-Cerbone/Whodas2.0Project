const PDFDocument = require("pdfkit");
const fs = require("fs");

const doc = new PDFDocument({
  margin: 50,
  size: "A4",
  info: {
    Title: "WHODAS 2.0 Platform - Documento Funzionale",
    Author: "WHODAS 2.0 Platform Team",
    Subject: "Specifica Funzionale Completa",
    Keywords: "WHODAS, disabilità, assessment, microservizi, Keycloak, Angular",
    CreationDate: new Date(),
  },
});

// ============ STYLE CONSTANTS ============
const FONTS = {
  normal: "Helvetica",
  bold: "Helvetica-Bold",
  italic: "Helvetica-Oblique",
  boldItalic: "Helvetica-BoldOblique",
};

const SIZES = {
  title: 26,
  h1: 20,
  h2: 16,
  h3: 14,
  h4: 12,
  body: 10,
  small: 9,
  tableHeader: 8,
  tableCell: 7.5,
  caption: 8,
};

const COLORS = {
  primary: "#0d6efd",
  dark: "#000000",        // Nero puro per massima leggibilità
  gray: "#333333",        // Grigio scuro per testo secondario
  lightGray: "#f8f9fa",
  tableHeaderBg: "#0d6efd",
  tableHeaderText: "#ffffff",
  tableAltRow: "#f8f9fa",
};

const SPACING = {
  xs: 4,
  sm: 8,
  md: 12,
  lg: 16,
  xl: 24,
  xxl: 32,
};

// ============ HELPER FUNCTIONS ============
function setFont(style = "normal", size = SIZES.body, color = COLORS.dark) {
  doc.font(FONTS[style]).fontSize(size).fillColor(color);
}

function addSpacer(size = SPACING.md) {
  doc.moveDown(size / 14);
}

function addTitle(text) {
  setFont("bold", SIZES.title);
  doc.text(text, { align: "center" });
  addSpacer(SPACING.xxl);
}

function addSubtitle(text) {
  setFont("normal", SIZES.h2);
  doc.text(text, { align: "center" });
  addSpacer(SPACING.lg);
}

function addHeading(text, level = 1) {
  const size = SIZES[`h${level}`] || SIZES.h2;
  const color = level === 1 ? COLORS.primary : COLORS.dark;
  setFont("bold", size, color);
  doc.text(text);
  // Reset to default dark for subsequent text
  doc.fillColor(COLORS.dark);
  addSpacer(SPACING.md);
}

function addBody(text, indent = 0) {
  setFont("normal", SIZES.body, COLORS.dark);
  doc.text(text, { indent, align: "justify", lineGap: 2 });
  addSpacer(SPACING.sm);
}

function addBullet(text, indent = 20, bullet = "•") {
  setFont("normal", SIZES.body, COLORS.dark);
  const x = doc.page.margins.left + indent;
  const startY = doc.y;
  doc.text(bullet, x - 15, startY, { width: 15, align: "right" });
  doc.text(text, x, startY, { width: doc.page.width - doc.page.margins.left - doc.page.margins.right - indent, align: "left" });
  doc.y = Math.max(doc.y, startY + doc.currentLineHeight() * 1.2);
  addSpacer(SPACING.xs);
}

function addBulletList(items, indent = 20) {
  items.forEach(item => addBullet(item, indent));
  addSpacer(SPACING.xs);
}

function addTable(headers, rows, options = {}) {
  const {
    colWidths = null,
    fontSize = SIZES.tableCell,
    headerFontSize = SIZES.tableHeader,
    rowHeight = 18,
    headerHeight = 22,
    minRowHeight = 16,
  } = options;

  const pageWidth = doc.page.width - doc.page.margins.left - doc.page.margins.right;
  const numCols = headers.length;
  const widths = colWidths || Array(numCols).fill(pageWidth / numCols);
  
  // Calculate required height
  const estimateRowHeight = (text, width) => {
    const charsPerLine = Math.max(1, Math.floor(width / (fontSize * 0.5)));
    const lines = Math.ceil(String(text).length / charsPerLine);
    return Math.max(minRowHeight, lines * (fontSize + 2));
  };

  const drawHeader = (y) => {
    // Header background
    doc.rect(doc.page.margins.left, y, pageWidth, headerHeight)
       .fill(COLORS.tableHeaderBg);
    
    // Header text
    setFont("bold", headerFontSize, COLORS.tableHeaderText);
    let x = doc.page.margins.left;
    headers.forEach((header, i) => {
      const padding = 4;
      doc.text(String(header), x + padding, y + 5, { 
        width: widths[i] - padding * 2, 
        align: "left" 
      });
      x += widths[i];
    });
  };

  const drawRow = (row, y, rowIndex) => {
    // Alternating row background
    if (rowIndex % 2 === 1) {
      doc.rect(doc.page.margins.left, y, pageWidth, rowHeight)
         .fill(COLORS.tableAltRow);
    }
    
    setFont("normal", fontSize, COLORS.dark);
    let x = doc.page.margins.left;
    let maxHeight = rowHeight;
    
    row.forEach((cell, i) => {
      const padding = 4;
      const cellText = String(cell);
      const textHeight = estimateRowHeight(cellText, widths[i] - padding * 2);
      maxHeight = Math.max(maxHeight, textHeight);
      
      doc.text(cellText, x + padding, y + 3, { 
        width: widths[i] - padding * 2, 
        align: "left" 
      });
      x += widths[i];
    });
    
    return maxHeight;
  };

  // Check if we need a new page for header
  if (doc.y > doc.page.height - 100) {
    doc.addPage();
  }

  // Draw header
  const headerY = doc.y;
  drawHeader(headerY);
  doc.y = headerY + headerHeight;

  // Draw rows
  rows.forEach((row, rowIndex) => {
    // Check page break
    if (doc.y > doc.page.height - 80) {
      doc.addPage();
      // Redraw header on new page
      const newHeaderY = doc.y;
      drawHeader(newHeaderY);
      doc.y = newHeaderY + headerHeight;
    }
    
    const rowHeightCalc = drawRow(row, doc.y, rowIndex);
    doc.y += rowHeightCalc + 2;
  });
  
  addSpacer(SPACING.md);
}

function addKeyValue(key, value, indent = 0) {
  setFont("bold", SIZES.body, COLORS.dark);
  doc.text(`${key}: `, { indent, continued: true });
  setFont("normal", SIZES.body, COLORS.dark);
  doc.text(value);
  addSpacer(SPACING.xs);
}

function addPageBreak() {
  doc.addPage();
}

function addHorizontalRule() {
  doc.moveTo(doc.page.margins.left, doc.y + 4)
     .lineTo(doc.page.width - doc.page.margins.right, doc.y + 4)
     .strokeColor(COLORS.primary)
     .lineWidth(1)
     .stroke();
  doc.strokeColor(COLORS.dark);
  addSpacer(SPACING.md);
}

// ============ DOCUMENT CONTENT ============

// ----- TITLE PAGE -----
doc.moveDown(6);
addTitle("WHODAS 2.0 Platform");
addSubtitle("Documento Funzionale Completo");
addSpacer(SPACING.xl);

setFont("normal", 14, COLORS.dark);
doc.text("Versione 1.0", { align: "center" });
addSpacer(SPACING.md);
doc.text(new Date().toLocaleDateString("it-IT", { 
  year: "numeric", month: "long", day: "numeric" 
}), { align: "center" });
addSpacer(SPACING.md);
doc.text("Progetto: Whodas2.0Project", { align: "center" });
addSpacer(SPACING.xl);

setFont("italic", 11, COLORS.gray);
doc.text("Classificazione: Interno / Riservato", { align: "center" });

addPageBreak();

// ----- TABLE OF CONTENTS -----
addHeading("Indice", 1);
addHorizontalRule();

const toc = [
  "1. Introduzione e Panoramica del Sistema",
  "2. Architettura di Sistema",
  "3. Microservizi Backend",
  "4. Frontend Angular",
  "5. Autenticazione e Autorizzazione (Keycloak + LDAP)",
  "6. Database Schema",
  "7. API Gateway e Comunicazione tra Servizi",
  "8. Flusso Registrazione Utenti",
  "9. Servizio Notifiche e Integrazione Navbar",
  "10. Mail Server e Configurazione SMTP",
  "11. Deployment e Infrastruttura",
  "12. Variabili d'Ambiente e Configurazione",
  "13. Appendici",
];

setFont("normal", SIZES.body, COLORS.dark);
toc.forEach((item, i) => {
  doc.text(item, { indent: 20 });
  if (i < toc.length - 1) addSpacer(SPACING.xs);
});

addPageBreak();

// ============================================================
// 1. INTRODUZIONE
// ============================================================
addHeading("1. Introduzione e Panoramica del Sistema", 1);
addHorizontalRule();

addBody(
  "WHODAS 2.0 Platform è una piattaforma web enterprise per la gestione completa del processo di valutazione della disabilità "
  + "secondo il protocollo WHODAS 2.0 (WHO Disability Assessment Schedule 2.0) dell'Organizzazione Mondiale della Sanità. "
  + "La piattaforma supporta la somministrazione del questionario a 36 item, il calcolo automatico dei punteggi per i 6 domini "
  + "funzionali, la generazione di certificati PDF ufficiali, la gestione documentale con OCR, e un sistema di notifiche in tempo reale."
);

addBody("Obiettivi principali:");
addBulletList([
  "Somministrazione guidata del questionario WHODAS 2.0 (auto-somministrato, intervistatore, proxy)",
  "Calcolo automatico punteggi (0-100 per dominio, interpretazione: NONE/MILD/MODERATE/SEVERE/EXTREME)",
  "Generazione certificati PDF con firma digitale e dati anagrafici paziente",
  "Gestione pazienti, anagrafica, storico valutazioni",
  "Single Sign-On aziendale via Keycloak con federazione LDAP",
  "Registrazione self-service nuovi utenti con provisioning automatico LDAP/Keycloak",
  "Notifiche push real-time via Server-Sent Events (SSE)",
  "Import/Export documenti con OCR (Tesseract) per digitalizzazione cartaceo",
]);

addPageBreak();

// ============================================================
// 2. ARCHITETTURA
// ============================================================
addHeading("2. Architettura di Sistema", 1);
addHorizontalRule();

addBody(
  "L'architettura segue il pattern Microservices con API Gateway centrale. Tutti i client (frontend Angular) comunicano "
  + "esclusivamente attraverso il Gateway sulla porta 7001. Il Gateway instrada le richieste ai microservizi appropriati, "
  + "gestisce l'autenticazione JWT via introspection Keycloak, e aggrega la documentazione OpenAPI/Swagger."
);

addHeading("Componenti infrastrutturali:", 2);

addTable(
  ["Componente", "Tecnologia", "Porta", "Descrizione"],
  [
    ["Frontend", "Angular 18", "4200 (dev) / 80 (prod)", "SPA standalone components, Bootstrap 5"],
    ["API Gateway", "Spring Cloud Gateway", "7001", "Routing, Auth proxy, JWT introspection, Swagger aggregation"],
    ["PostgreSQL Main", "PostgreSQL 16", "5432", "Database applicativo principale (schema whodas)"],
    ["PostgreSQL Keycloak", "PostgreSQL 16", "internal", "Database interno Keycloak"],
    ["Keycloak", "Keycloak 23.0.7", "8180 (8080 internal)", "Identity Provider OIDC/SAML, realm whodas-realm"],
    ["OpenLDAP", "osixia/openldap 1.5.0", "389", "User federation, base DN dc=whodascompany,dc=local"],
    ["Mail Server", "docker-mailserver", "25/587", "SMTP relay via Outlook (smtp-mail.outlook.com:587)"],
  ],
  { colWidths: [100, 100, 80, 220] }
);

addBody("Diagramma architetturale (fonte: architecture.mmd):");
setFont("italic", SIZES.small, COLORS.gray);
doc.text(
  "Frontend (Angular) → [HTTPS/80] → Reverse Proxy (nginx) → [HTTP/7001] → API Gateway → " +
  "Microservizi (7002-7008) + Keycloak (8180) + LDAP (389) + PostgreSQL (5432) + Mail Server (25/587)",
  { indent: 20, align: "left" }
);
addSpacer(SPACING.md);

addPageBreak();

// ============================================================
// 3. MICROSERVIZI BACKEND
// ============================================================
addHeading("3. Microservizi Backend", 1);
addHorizontalRule();

addBody(
  "Tutti i microservizi sono moduli Maven Spring Boot 3.4.2 (Java 21) con dipendenza comune whodas-common. "
  + "Ogni servizio espone API REST documentate con SpringDoc OpenAPI 2.8.4 e registra i propri endpoint nel Gateway "
  + "tramite configurazione application.yml."
);

addTable(
  ["Servizio", "Porta", "Package Base", "Responsabilità Principali"],
  [
    ["whodas-gateway", "7001", "it.whodas.gateway", "Routing, AuthController, TokenValidationGlobalFilter, Swagger aggregation"],
    ["whodas-user-service", "7008", "it.whodas.userservice", "Registrazione self-service, check CF/email, LDAP create, Keycloak sync, password reset, email"],
    ["whodas-patient-service", "7002", "it.whodas.patientservice", "CRUD Pazienti, ricerca per CF/cognome, validazione codice fiscale italiano"],
    ["whodas-questionnaire-service", "7003", "it.whodas.questionnaireservice", "Catalogo 36 item WHODAS 2.0, 6 domini"],
    ["whodas-assessment-service", "7004", "it.whodas.assessmentservice", "Creazione assessment, scoring Likert 0-4, interpretazione disabilità, linkage tipo compilazione"],
    ["whodas-certificate-service", "7005", "it.whodas.certificateservice", "Generazione PDF certificati (iText 8/AcroForm), notifiche integrate, dominio scores"],
    ["whodas-document-service", "7006", "it.whodas.documentservice", "Import/Export documenti, OCR (Tess4J/Tesseract), PDFBox, Apache POI, estrazione campi"],
    ["whodas-notification-service", "7007", "it.whodas.notificationservice", "Persistenza notifiche, SSE stream, badge count, mark read/delete"],
    ["whodas-common", "(lib)", "it.whodas.common", "DTO condivisi, entità JPA, eccezioni, SecurityConfig, KeycloakClient, LdapClient"],
  ],
  { colWidths: [100, 50, 100, 250] }
);

addHeading("Tecnologie trasversali:", 2);

addTable(
  ["Area", "Libreria/Framework", "Versione"],
  [
    ["API Documentation", "SpringDoc OpenAPI / Swagger UI", "2.8.4"],
    ["Database", "PostgreSQL JDBC Driver", "42.7.5"],
    ["Mapping", "MapStruct / ModelMapper", "1.6.3 / 2.4.1"],
    ["PDF Generation", "iText 8 Core", "8.0.4"],
    ["PDF Manipulation", "Apache PDFBox", "3.0.5"],
    ["Office Documents", "Apache POI", "5.4.0"],
    ["OCR", "Tess4J (Tesseract wrapper)", "5.7.1"],
    ["Monitoring", "Spring Boot Actuator + Micrometer", "3.4.2"],
    ["Testing", "Testcontainers, JUnit 5, Mockito", "Latest"],
  ],
  { colWidths: [120, 180, 100] }
);

addPageBreak();

// ============================================================
// 4. FRONTEND ANGULAR
// ============================================================
addHeading("4. Frontend Angular", 1);
addHorizontalRule();

addBody(
  "Applicazione Angular 18 con standalone components, lazy loading per route, Bootstrap 5 per UI, "
  + "FontAwesome + Bootstrap Icons per icone. Comunicazione via HttpClient con AuthInterceptor che aggiunge "
  + "header Authorization: Basic base64(username:access_token). Real-time notifications via SSE (fetch + TextDecoderStream)."
);

addHeading("Struttura Route (routing.module.ts):", 2);

addTable(
  ["Path", "Component", "Guard", "Descrizione"],
  [
    ["/login", "HeaderComponent (login)", "LoginGuard", "Form login username/password, link registrazione"],
    ["/register", "RegistrationComponent", "LoginGuard", "Registrazione 12 campi, check CF/email on-blur"],
    ["/forgot-password", "ForgotPasswordComponent", "LoginGuard", "Recupero password via email"],
    ["/reset-password", "ResetPasswordComponent", "LoginGuard", "Reset password con token"],
    ["/dashboard", "DashboardComponent", "AuthGuard", "Home utente autenticato"],
    ["/patients", "PatientListComponent", "AuthGuard", "Elenco pazienti con ricerca"],
    ["/patients/new", "PatientFormComponent", "AuthGuard", "Nuovo paziente"],
    ["/patients/edit/:id", "PatientFormComponent", "AuthGuard", "Modifica paziente"],
    ["/questionnaire", "QuestionnaireAssessmentComponent", "AuthGuard", "Selezione paziente + tipo compilazione"],
    ["/questionnaire/:patientId", "QuestionnaireAssessmentComponent", "AuthGuard", "Questionario per paziente specifico"],
    ["/assessment/run/:patientId", "QuestionnaireRunnerComponent", "AuthGuard", "Runner step-by-step 36 item"],
    ["/documents", "DocumentUploadComponent", "AuthGuard", "Upload documenti"],
    ["/documents/download", "DocumentDownloadComponent", "AuthGuard", "Download documenti"],
    ["/documents/history", "DocumentHistoryComponent", "AuthGuard", "Storico import/export"],
    ["/certificates", "CertificateManagementComponent", "AuthGuard", "Gestione certificati"],
    ["/notifications", "NotificationListComponent", "AuthGuard", "Elenco notifiche complete"],
    ["/users", "UserManagementComponent", "AuthGuard", "Gestione utenti (admin)"],
  ],
  { colWidths: [130, 120, 70, 180] }
);

addHeading("Componenti UI chiave:", 2);

addTable(
  ["Componente", "File", "Funzione"],
  [
    ["Navbar", "app.component.html/ts", "Brand, menu, user badge, notification bell, logout"],
    ["Login", "components/header/login.component.ts", "Form login, validazione, redirect"],
    ["Registration", "components/registration/registration.component.ts", "12 campi, check duplicati, auto-login"],
    ["NotificationPanel", "components/notification-panel/", "Bell icon + badge + dropdown (mark all read, delete, gestisci)"],
    ["AuthInterceptor", "interceptors/auth.interceptor.ts", "Header Basic auth, 401 → logout"],
    ["AuthService", "services/auth.service.ts", "Token storage localStorage, JWT decode, session check"],
    ["NotificationService", "services/notification.service.ts", "SSE connect, load, mark read, count"],
  ],
  { colWidths: [100, 160, 240] }
);

addPageBreak();

// ============================================================
// 5. AUTENTICAZIONE E AUTORIZZAZIONE
// ============================================================
addHeading("5. Autenticazione e Autorizzazione (Keycloak + LDAP)", 1);
addHorizontalRule();

addHeading("5.1 Keycloak Realm Configuration", 2);

const keycloakConfig = [
  ["Realm", "whodas-realm (display: WHODAS 2.0)"],
  ["SSL Required", "external"],
  ["Access Token Lifespan", "3600s (1h)"],
  ["SSO Session Idle / Max", "1800s / 36000s"],
  ["Registration", "enabled"],
  ["Login with email", "enabled"],
  ["Duplicate emails", "disabled"],
  ["Reset Password", "enabled"],
  ["Edit Username", "disabled"],
  ["Client ID", "whodas20-client"],
  ["Client Type", "confidential"],
  ["Client Secret", "whodas20-client-key"],
  ["Standard Flow", "ON"],
  ["Direct Access Grants", "ON"],
  ["Service Accounts", "ON"],
  ["Implicit Flow", "OFF"],
  ["Redirect URIs", "http://localhost:4200/*"],
  ["Access Token Lifespan (client)", "3600s"],
  ["Refresh Token Lifespan", "86400s"],
  ["Client Scope 'whodas-audience'", "Audience Mapper → adds 'whodas20-client' to token audience"],
];

keycloakConfig.forEach(([k, v]) => addKeyValue(k, v, 20));

addHeading("5.2 LDAP Federation", 2);

const ldapConfig = [
  ["Provider", "OpenLDAP (osixia/openldap:1.5.0) su ldap://ldap:389"],
  ["Base DN", "dc=whodascompany,dc=local"],
  ["Bind DN", "cn=admin,dc=whodascompany,dc=local (password: admin)"],
  ["Users DN", "ou=users,dc=whodascompany,dc=local"],
  ["Username LDAP Attribute", "uid"],
  ["Edit Mode", "READ_ONLY (Keycloak non modifica LDAP)"],
  ["Import Enabled", "true (sync periodico)"],
  ["Bootstrap LDIF", "ldap/bootstrap.ldif: crea ou=users + utente seed whodas_user"],
];

ldapConfig.forEach(([k, v]) => addKeyValue(k, v, 20));

addHeading("5.3 Flusso Autenticazione Frontend → Gateway → Keycloak", 2);

addTable(
  ["Step", "Attore", "Azione", "Endpoint / Dettaglio"],
  [
    ["1", "FE AuthService.login()", "POST credenziali", "/api/v1/auth/login (gateway)"],
    ["2", "Gateway AuthController", "Password grant a Keycloak", "POST /realms/whodas-realm/protocol/openid-connect/token"],
    ["3", "Keycloak", "Ritorna access_token + refresh_token", "JWT RS256, audience=whodas20-client"],
    ["4", "FE", "Salva in localStorage", "auth_token, auth_username, auth_user (decoded JWT)"],
    ["5", "FE AuthInterceptor", "Aggiunge header a ogni request", "Authorization: Basic base64(username:access_token)"],
    ["6", "Gateway TokenValidationGlobalFilter", "Introspect token", "POST /realms/whodas-realm/protocol/openid-connect/token/introspect"],
    ["7", "Keycloak", "Ritorna active, username, sub, exp", "Se active=true → request prosegue"],
    ["8", "FE (401)", "Interceptor cattura 401", "authService.logout() → redirect /login"],
    ["9", "Refresh", "POST /api/v1/auth/refresh", "Refresh token grant"],
  ],
  { colWidths: [40, 100, 130, 230] }
);

addHeading("5.4 Ruoli e Autorizzazioni", 2);
addBulletList([
  "Realm Role: 'user' (standard) - assegnata a tutti gli utenti via LDAP sync",
  "Frontend AuthGuard: controlla solo isLoggedIn() (token presente + non scaduto)",
  "Backend SecurityConfig (gateway): attualmente permitAll() su tutte le route; JWT validation configurata ma non enforced (vedi KEYCLOAK_SETUP.md)",
]);

addPageBreak();

// ============================================================
// 6. DATABASE SCHEMA
// ============================================================
addHeading("6. Database Schema (PostgreSQL 16)", 1);
addHorizontalRule();

addBody(
  "Database unico 'whodas' con tabelle logicamente partizionate per servizio. "
  + "Script DDL in whodas-be/DLLDB/ (001-014). Nessuno schema PostgreSQL fisico; le tabelle condividono il namespace public "
  + "ma sono concettualmente separate per servizio."
);

addTable(
  ["Tabella", "Servizio", "Colonne Chiave", "Vincoli / Note"],
  [
    ["patients", "patient-service", "id, fiscal_code(UK), first_name, last_name, birth_date, gender, address, phone, email", "fiscal_code unique, Italian CF validation"],
    ["questionnaire_items", "questionnaire-service", "item_code(PK), domain, domain_label, question_text, icf_code, order_num", "36 record fissi, 6 domini WHODAS 2.0"],
    ["tab_type_compile_quest", "assessment-service", "id, description", "3 tipi: Autosomministrato, Intervistatore, Proxy"],
    ["assessments", "assessment-service", "id, patient_id, version, status(DRAFT/COMPLETED), mode, scores, interpretation, compile_type_id(FK)", "patient_id VARCHAR (no FK cross-service), interpretation CHECK"],
    ["item_responses", "assessment-service", "id, assessment_id(FK), item_code, domain, score(0-4), days", "score CHECK 0-4"],
    ["certificates", "certificate-service", "id, certificate_number(UK), assessment_id, patient_id, issue_date, valid_until, status, doctor_info", "certificate_number unique"],
    ["certificate_domain_scores", "certificate-service", "id, certificate_id(FK), domain, score", "Per-domain breakdown"],
    ["document_imports", "document-service", "id, file_name, checksum, extraction_method, status, patient_id, assessment_id, raw_text, content(BYTEA)", "Trace import completo"],
    ["document_import_fields", "document-service", "id, import_id(FK), field_name, field_value, confidence", "OCR extracted fields"],
    ["document_import_items", "document-service", "id, import_id(FK), item_code, domain, score, days", "WHODAS items from document"],
    ["notifications", "notification-service", "id(seq), tipo_obj, type_message, oggetto, description, data_spedizione, data_lettura, data_elimina, stato(SPEDITO/LETTO/MODIFICATO/CANCELLATO), user_id, username", "stato CHECK, sequence notification_seq"],
    ["registered_users", "user-service", "id, username, password_hash, first_name, last_name, fiscal_code(UK), email(UK), status(ATTIVO/SCADUTO/CANCELLATO), ldap_uid, keycloak_user_id, registered_at", "Self-registration audit trail"],
    ["password_reset_tokens", "user-service", "id, token(UK), username, email, expiry_date, used, created_at", "Password reset workflow"],
  ],
  { colWidths: [80, 80, 180, 160] }
);

addHeading("Script DDL rilevanti (whodas-be/DLLDB/):", 2);

addTable(
  ["File", "Descrizione"],
  [
    ["001_create_schema.sql", "Creazione tabelle base (patients, questionnaire_items, type_compile)"],
    ["002_create_assessments.sql", "Assessments + item_responses"],
    ["003_create_certificates.sql", "Certificati + domain_scores"],
    ["004_create_documents.sql", "Document imports/fields/items"],
    ["005_create_notifications.sql", "Tabella notifications + sequence"],
    ["006_create_registered_users.sql", "Registered users + password_reset_tokens"],
    ["007_indexes_performance.sql", "Indici per performance query"],
    ["008_align_schema.sql", "Allineamento idempotente (widen mode, backfill domain, CHECK constraints)"],
    ["009_questionnaire_data.sql", "Seed 36 item WHODAS 2.0"],
    ["010_type_compile_quest_data.sql", "Seed 3 tipi compilazione"],
    ["011_notifications.sql", "Notifiche (stato, sequence)"],
    ["012_seed_test_data.sql", "~58k record test: 600 pazienti, 1800 assessment, 58k item_responses, 780 cert, 4700 domain scores"],
    ["013_registered_users.sql", "Self-registration table"],
    ["014_password_reset_tokens.sql", "Password reset tokens"],
  ],
  { colWidths: [150, 350] }
);

addPageBreak();

// ============================================================
// 7. API GATEWAY
// ============================================================
addHeading("7. API Gateway e Comunicazione tra Servizi", 1);
addHorizontalRule();

addHeading("7.1 Route Configuration (gateway application.yml)", 2);

addTable(
  ["Route Pattern", "Target Service", "URI Template"],
  [
    ["/api/v1/auth/**", "gateway (local)", "lb://auth-controller (AuthController)"],
    ["/api/v1/patients/**", "patient-service", "${PATIENT_SERVICE_URL:http://patient-service:7002}"],
    ["/api/v1/questionnaire/**", "questionnaire-service", "${QUESTIONNAIRE_SERVICE_URL:http://questionnaire-service:7003}"],
    ["/api/v1/assessments/**", "assessment-service", "${ASSESSMENT_SERVICE_URL:http://assessment-service:7004}"],
    ["/api/v1/type-compile-quest/**", "assessment-service", "${ASSESSMENT_SERVICE_URL:http://assessment-service:7004}"],
    ["/api/v1/certificates/**", "certificate-service", "${CERTIFICATE_SERVICE_URL:http://certificate-service:7005}"],
    ["/api/v1/documents/**", "document-service", "${DOCUMENT_SERVICE_URL:http://document-service:7006}"],
    ["/api/v1/notifications/**", "notification-service", "${NOTIFICATION_SERVICE_URL:http://notification-service:7007}"],
    ["/api/v1/registration/**", "user-service", "${USER_SERVICE_URL:http://user-service:7008}"],
    ["/v3/api-docs/**", "Aggregated", "Service-specific OpenAPI docs"],
  ],
  { colWidths: [140, 110, 250] }
);

addHeading("7.2 Cross-Service Communication", 2);
addBulletList([
  "FE → Gateway (7001) → Microservizio (tutto via /api/v1/*)",
  "Gateway → Keycloak per token introspection (Internal: http://keycloak:8080)",
  "Document Service → Patient/Questionnaire/Assessment Services (diretto via service URLs)",
  "Certificate Service → Notification Service (async, fire-and-forget)",
  "User Service → LDAP (create) → Keycloak (sync + role assign) → DB (audit)",
]);

addHeading("7.3 Swagger/OpenAPI Aggregation", 2);
addBody(
  "Gateway espone Swagger UI su /swagger-ui.html aggregando /v3/api-docs di tutti i servizi. "
  + "Ogni servizio configura springdoc.api-docs.path=/v3/api-docs e springdoc.swagger-ui.path=/swagger-ui.html."
);

addPageBreak();

// ============================================================
// 8. FLUSSO REGISTRAZIONE
// ============================================================
addHeading("8. Flusso Registrazione Utenti (Self-Service)", 1);
addHorizontalRule();

addBody("Requisito: RichiestaPerNuovaUtenza.txt - Già implementato in codebase");

addHeading("8.1 Frontend (/register - RegistrationComponent)", 2);

addTable(
  ["Campo", "Tipo", "Validazione", "Note"],
  [
    ["username", "text", "required, unique", "Login Keycloak/LDAP"],
    ["password", "password", "required, min 8", "Confirm password field"],
    ["firstName", "text", "required", "Nome"],
    ["lastName", "text", "required", "Cognome"],
    ["birthDate", "date", "required", "Data nascita"],
    ["fiscalCode", "text", "required, 16 chars, unique", "CF italiano, check on-blur"],
    ["address", "text", "required", "Indirizzo"],
    ["postalCode", "text", "required, 5 digits", "CAP"],
    ["comune", "text", "required", "Comune"],
    ["city", "text", "required", "Città/Provincia"],
    ["phone", "tel", "required", "Telefono"],
    ["email", "email", "required, unique", "Check on-blur, email notifica"],
  ],
  { colWidths: [80, 60, 120, 240] }
);

addBody("Logica on-blur: registrationService.checkFiscalCode() e checkEmail() → AlertModalService mostra warning se duplicato");
addBody("Submit: registrationService.register() → POST /api/v1/registration → auto-login → /dashboard");
addBody("Login page: pulsante 'Nuova registrazione' → navigate('/register'); query param 'registered=true' mostra messaggio successo");

addHeading("8.2 Backend (User Service - RegistrationController/Service)", 2);

addTable(
  ["Step", "Operazione", "Dettaglio"],
  [
    ["1", "Validazione input", "Bean Validation @Valid"],
    ["2", "Check unicità", "CF, email, username in registered_users table"],
    ["3", "LDAP Create", "LdapClient.createUser() → entry in ou=users,dc=whodascompany,dc=local"],
    ["4", "Keycloak Sync", "Trigger full sync LDAP provider, wait for user, assign realm role 'user'"],
    ["5", "DB Audit", "Save RegisteredUser (status=ATTIVO, ldap_uid, keycloak_user_id)"],
    ["6", "Rollback on failure", "Se Keycloak sync fallisce → LdapClient.deleteUser()"],
    ["7", "Response", "Ritorna RegisteredUserDTO con ID"],
  ],
  { colWidths: [40, 100, 360] }
);

addHeading("8.3 Docker Compose Integration", 2);
addBody(
  "Container coinvolti: user-service (7008), ldap (389), keycloak (8180), keycloak-db, keycloak-setup (one-shot). "
  + "Tutti definiti in docker-compose.yml con depends_on e healthcheck appropriati."
);

addPageBreak();

// ============================================================
// 9. NOTIFICHE
// ============================================================
addHeading("9. Servizio Notifiche e Integrazione Navbar", 1);
addHorizontalRule();

addBody("Requisito: RichiestaPerTipoCompilazione.txt - Già implementato in codebase");

addHeading("9.1 Backend (Notification Service - porta 7007)", 2);

addTable(
  ["Endpoint", "Metodo", "Descrizione"],
  [
    ["/api/v1/notifications", "GET", "Lista paginata notifiche utente (filter tipo_obj, stato, date)"],
    ["/api/v1/notifications/unread", "GET", "Solo non lette"],
    ["/api/v1/notifications/count/unread", "GET", "Conteggio per badge navbar"],
    ["/api/v1/notifications/stream", "GET (SSE)", "Server-Sent Events stream real-time"],
    ["/api/v1/notifications/{id}/read", "PUT", "Marca come letta"],
    ["/api/v1/notifications/read-all", "PUT", "Marca tutte come lette"],
    ["/api/v1/notifications/{id}", "DELETE", "Elimina notifica (soft delete: stato=CANCELLATO)"],
  ],
  { colWidths: [150, 70, 280] }
);

addBody("Tabella notifications: id (sequence), tipo_obj, type_message, oggetto, description, data_spedizione, data_lettura, data_elimina, stato (SPEDITO/LETTO/MODIFICATO/CANCELLATO), user_id, username");

addHeading("9.2 Frontend Integration", 2);

addTable(
  ["Componente", "Funzione"],
  [
    ["NotificationService", "SSE connect (fetch + TextDecoderStream), loadNotifications, loadUnread, countUnread, markAsRead, markAllAsRead, deleteNotification, filterNotifications"],
    ["NotificationPanelComponent", "Bell icon con badge count, dropdown panel (unread list, mark all read, delete, 'Gestisci' → /notifications)"],
    ["AppComponent (navbar)", "Hosts <app-notification-panel>, connects SSE on navbar show, disconnects on hide, blocks browser back button"],
    ["NotificationListComponent", "Pagina completa /notifications con tabella, filtri, paginazione, azioni bulk"],
  ],
  { colWidths: [120, 380] }
);

addHeading("9.3 Flusso SSE", 2);
addBulletList([
  "1. AppComponent.ngOnInit() → notificationService.connectSSE() (se autenticato)",
  "2. GET /api/v1/notifications/stream (Authorization header via interceptor)",
  "3. Backend: SseEmitter per utente, invia eventi su nuova notifica",
  "4. FE: TextDecoderStream decodifica chunk → parse JSON → notificationSubject.next() → badge aggiornato real-time",
  "5. Disconnessione: route change → disconnectSSE() o logout → cleanup",
]);

addPageBreak();

// ============================================================
// 10. MAIL SERVER
// ============================================================
addHeading("10. Mail Server e Configurazione SMTP", 1);
addHorizontalRule();

addHeading("10.1 docker-mailserver (Container mailserver)", 2);

addTable(
  ["Parametro", "Valore"],
  [
    ["Image", "docker.io/mailserver/docker-mailserver:latest"],
    ["Hostname", "mail.whodas.local"],
    ["Domain", "whodas.local"],
    ["Ports", "25 (SMTP), 587 (Submission)"],
    ["Relay Host", "[smtp-mail.outlook.com]:587"],
    ["TLS", "encrypt (STARTTLS)"],
    ["SASL Auth", "enabled"],
    ["SASL Credentials", "TUA_EMAIL@esempio.dominio : TUA_APP_PASSWORD_OUTLOOK (App Password Outlook)"],
    ["My Networks", "172.0.0.0/8, 10.0.0.0/8, 192.168.0.0/16"],
    ["Disabled Services", "POP3, IMAP, ClamAV, Rspamd, Fail2Ban, Postgrey"],
  ],
  { colWidths: [120, 380] }
);

addHeading("10.2 User Service Mail Config (application.yml)", 2);

addTable(
  ["Proprietà", "Valore (da .env)"],
  [
    ["spring.mail.host", "${MAIL_HOST:smtp-mail.outlook.com}"],
    ["spring.mail.port", "${MAIL_PORT:587}"],
["spring.mail.username", "${MAIL_USERNAME:TUA_EMAIL@esempio.dominio}"],
        ["spring.mail.password", "${MAIL_PASSWORD:TUA_APP_PASSWORD_OUTLOOK}"],
    ["spring.mail.properties.mail.smtp.auth", "true"],
    ["spring.mail.properties.mail.smtp.starttls.enable", "true"],
    ["app.email.enabled", "${APP_EMAIL_ENABLED:true}"],
    ["app.frontend.url", "${APP_FRONTEND_URL:http://localhost}"],
  ],
  { colWidths: [200, 300] }
);

addBody("Email inviate: conferma registrazione, reset password, notifiche sistema. Template in user-service/src/main/resources/templates/.");

addPageBreak();

// ============================================================
// 11. DEPLOYMENT
// ============================================================
addHeading("11. Deployment e Infrastruttura", 1);
addHorizontalRule();

addHeading("11.1 Docker Compose (whodas-be/docker-compose.yml)", 2);
addBody(
  "Stack completo: 15 container (9 microservizi + 2 DB + Keycloak + LDAP + Mail + Keycloak-setup). "
  + "Network: whodas-be_default (bridge). Volumi named per persistenza: "
  + "postgres_data, keycloak_db_data, ldap_data, ldap_config, mailserver_data, mailserver_logs, mailserver_config."
);

addHeading("11.2 Healthchecks", 2);

addTable(
  ["Servizio", "Healthcheck"],
  [
    ["db (PostgreSQL)", "pg_isready -U postgres, interval 5s, retries 10"],
    ["keycloak-db", "pg_isready -U keycloak, interval 5s, retries 10"],
    ["mailserver", "nc -z localhost 25, interval 30s, start_period 60s"],
    ["Microservizi", "Spring Boot Actuator /actuator/health (configurato in ciascun servizio)"],
  ],
  { colWidths: [120, 380] }
);

addHeading("11.3 Produzione - Oracle Cloud (Oracle Linux 9)", 2);
addBody(
  "Migrazione effettuata via script migrate-local.ps1 (Windows) + migrate-remote.sh (Oracle Linux). "
  + "Immagini custom commitate come whodas/*:latest, immagini base pullate da registry pubblici. "
  + "docker-compose.prod.yml usa image: invece di build:. "
  + "Porte da aprire Security List/NSG: 22, 80, 7001-7008, 8180, 25, 587, 389, 5432 (opzionale). "
  + "Reverse proxy nginx su 80/443 → gateway 7001. Certificati Let's Encrypt per HTTPS."
);

addPageBreak();

// ============================================================
// 12. VARIABILI D'AMBIENTE
// ============================================================
addHeading("12. Variabili d'Ambiente e Configurazione", 1);
addHorizontalRule();

addBody("File template: .env.example (root project). Copiare in .env e valorizzare.");

addTable(
  ["Variabile", "Default", "Descrizione", "Criticità"],
  [
    ["DB_USERNAME", "postgres", "DB main user", "Alta"],
    ["DB_PASSWORD", "postgres", "DB main password", "Critica - cambiare!"],
    ["DB_NAME", "whodas", "DB main name", "Media"],
    ["KC_DB_USERNAME", "keycloak", "Keycloak DB user", "Alta"],
    ["KC_DB_PASSWORD", "keycloak", "Keycloak DB password", "Critica - cambiare!"],
    ["KC_DB_NAME", "keycloak", "Keycloak DB name", "Media"],
    ["KC_ADMIN_USER", "admin", "Keycloak admin username", "Media"],
    ["KC_ADMIN_PASS", "admin", "Keycloak admin password", "Critica - cambiare!"],
    ["LDAP_ADMIN_PASSWORD", "admin", "LDAP admin password", "Critica - cambiare!"],
    ["MAIL_HOST", "smtp-mail.outlook.com", "SMTP relay host", "Alta"],
    ["MAIL_PORT", "587", "SMTP port", "Media"],
        ["MAIL_USERNAME", "TUA_EMAIL@esempio.dominio", "SMTP username", "Alta"],
        ["MAIL_PASSWORD", "TUA_APP_PASSWORD_OUTLOOK", "SMTP password (App Password!)", "Critica - usare App Password Outlook"],
    ["SASL_PASSWD", "[smtp-mail.outlook.com]:587 user:pass", "Postfix SASL map", "Critica"],
    ["APP_FRONTEND_URL", "http://localhost", "Frontend URL per email/link", "Alta - IP pubblico prod"],
    ["KEYCLOAK_BASE_URL", "http://localhost:8180", "Keycloak base URL", "Alta - IP pubblico prod"],
  ],
  { colWidths: [130, 100, 180, 90] }
);

addBody("Generazione password sicure: openssl rand -base64 32");

addPageBreak();

// ============================================================
// 13. APPENDICI
// ============================================================
addHeading("13. Appendici", 1);
addHorizontalRule();

addHeading("13.1 Documenti di Riferimento", 2);

addTable(
  ["File", "Percorso", "Tipo"],
  [
    ["Architecture Diagram", "architecture.mmd", "Mermaid"],
    ["New User Registration Req", "RichiestaPerNuovaUtenza.txt", "Functional Spec"],
    ["Notification Type Compile Req", "RichiestaPerTipoCompilazione.txt", "Functional Spec"],
    ["Project Inception", "Partendo da questo file pdf allegat.txt", "Requirements"],
    ["Keycloak Setup Guide", "whodas-be/KEYCLOAK_SETUP.md", "Operations"],
    ["Manual Keycloak Setup", "whodas-be/MANUAL_KEYCLOAK_SETUP.md", "Operations"],
    ["Keycloak curl Commands", "whodas-be/KEYCLOAK_COMMANDS.txt", "Operations"],
    ["Keycloak Realm Export", "whodas-be/keycloak-realm.json", "Config"],
    ["LDAP Bootstrap", "whodas-be/ldap/bootstrap.ldif", "Config"],
    ["DB Scripts", "whodas-be/DLLDB/001-014*.sql", "DDL/DML"],
    ["Env Template", ".env.example", "Config"],
    ["WHODAS 2.0 Questionnaire PDF", "Questionario_WHODAS-2.0.pdf", "Reference"],
    ["Vademecum Somministrazione", "Vademecum_per_la_somministrazione_del_questionario_Whodas_2.0.pdf", "Reference"],
    ["Modello Certificato", "modello.pdf", "Reference"],
    ["12 Item Interviewer", "04 - 12 item intervistatore.pdf", "Reference"],
  ],
  { colWidths: [160, 220, 120] }
);

addHeading("13.2 Script di Utilità", 2);

addTable(
  ["Script", "Descrizione"],
  [
    ["migrate-local.ps1", "Migrazione locale → Oracle Cloud (save images, transfer via SCP)"],
    ["migrate-remote.sh", "Setup remoto Oracle Cloud (install Docker, load images, compose up)"],
    ["run-all.cmd / run-all-debug.cmd", "Avvio stack completo locale (Maven build + Docker Compose)"],
    ["seed-all.cmd", "Popolamento DB dati test (012_seed_test_data.sql)"],
    ["setup-keycloak.js / .bat / .ps1", "Provisioning automatizzato Keycloak realm"],
    ["check-db-users.ps1", "Verifica utenti DB/LDAP/Keycloak"],
    ["test-registration.ps1", "Test end-to-end registrazione nuovo utente"],
    ["test-token.ps1", "Validazione token JWT Keycloak"],
  ],
  { colWidths: [180, 320] }
);

addHeading("13.3 API Endpoints Summary", 2);
addBody("Vedere Swagger UI aggregato su Gateway: http://<host>:7001/swagger-ui.html");
addBody("Ogni servizio espone /v3/api-docs e /swagger-ui.html propri.");

// ----- FOOTER -----
addPageBreak();
addSpacer(SPACING.xxl);
addHorizontalRule();
addSpacer(SPACING.lg);

setFont("bold", 14, COLORS.dark);
doc.text("--- Fine Documento ---", { align: "center" });
addSpacer(SPACING.md);

setFont("normal", 10, COLORS.gray);
doc.text("Generato automaticamente il " + new Date().toLocaleString("it-IT"), { align: "center" });
addSpacer(SPACING.xs);
doc.text("WHODAS 2.0 Platform - Documento Funzionale v1.0", { align: "center" });

// ============ SAVE ============
const outputPath = "C:\\Progetti_Lavoro\\Personali\\Whodas2.0Project\\whodas-doc-funzionale.pdf";
doc.pipe(fs.createWriteStream(outputPath));
doc.end();

console.log("PDF generato correttamente: " + outputPath);