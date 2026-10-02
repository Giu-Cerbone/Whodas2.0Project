package it.whodas.document.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Risposta riconosciuta a un item WHODAS 2.0 in un documento importato.
 * La tabella conserva lo stato del riconoscimento (punteggio, confidenza e
 * sorgente) cosi' l'anteprima di un import passato resta fedele a quello che
 * era stato letto al momento del caricamento.
 */
@Entity
@Table(name = "document_import_items")
public class DocumentImportItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "import_id", nullable = false)
    private Long importId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "import_id", nullable = false, insertable = false, updatable = false)
    private DocumentImport documentImport;

    @Column(name = "item_code", nullable = false, length = 20)
    private String itemCode;

    @Column(name = "domain", length = 40)
    private String domain;

    @Column(name = "domain_label_it", length = 100)
    private String domainLabelIt;

    @Column(name = "question_text_it", length = 500)
    private String questionTextIt;

    @Column(name = "raw_value", length = 200)
    private String rawValue;

    @Column(name = "score")
    private Integer score;

    @Column(name = "confidence")
    private Double confidence;

    @Column(name = "source", length = 20)
    private String source;

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    @Column(name = "days")
    private Integer days;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public DocumentImportItem() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getImportId() {
        return importId;
    }

    public void setImportId(Long importId) {
        this.importId = importId;
    }

    public DocumentImport getDocumentImport() {
        return documentImport;
    }

    public void setDocumentImport(DocumentImport documentImport) {
        this.documentImport = documentImport;
    }

    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public String getDomainLabelIt() {
        return domainLabelIt;
    }

    public void setDomainLabelIt(String domainLabelIt) {
        this.domainLabelIt = domainLabelIt;
    }

    public String getQuestionTextIt() {
        return questionTextIt;
    }

    public void setQuestionTextIt(String questionTextIt) {
        this.questionTextIt = questionTextIt;
    }

    public String getRawValue() {
        return rawValue;
    }

    public void setRawValue(String rawValue) {
        this.rawValue = rawValue;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public Double getConfidence() {
        return confidence;
    }

    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Integer getDays() {
        return days;
    }

    public void setDays(Integer days) {
        this.days = days;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}