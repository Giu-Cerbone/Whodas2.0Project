package it.whodas.document.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Traccia di un documento WHODAS 2.0 caricato dal front-end: file originale,
 * modalita' di estrazione, esito e riferimenti al paziente/assessment.
 * Il file originale viene conservato per permettere il download successivo.
 */
@Entity
@Table(name = "document_imports")
public class DocumentImport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "file_type", length = 20)
    private String fileType;

    @Column(name = "content_type", length = 100)
    private String contentType;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(name = "file_checksum", length = 64)
    private String fileChecksum;

    @Column(name = "extraction_method", length = 20)
    private String extractionMethod;

    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "compile_type_id")
    private Long compileTypeId;

    @Column(name = "patient_id", length = 64)
    private String patientId;

    @Column(name = "patient_name", length = 200)
    private String patientName;

    @Column(name = "assessment_id")
    private Long assessmentId;

    @Column(name = "answers_imported")
    private Integer answersImported;

    @Column(name = "fields_extracted")
    private Integer fieldsExtracted;

    @Column(name = "extracted_text_length")
    private Integer extractedTextLength;

    @Lob
    @Column(name = "raw_text", columnDefinition = "TEXT")
    private String rawText;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "content", columnDefinition = "bytea")
    private byte[] content;

    @Lob
    @Column(name = "warnings", columnDefinition = "TEXT")
    private String warnings;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "documentImport", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DocumentImportField> fields = new ArrayList<>();

    public DocumentImport() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public Long getFileSizeBytes() {
        return fileSizeBytes;
    }

    public void setFileSizeBytes(Long fileSizeBytes) {
        this.fileSizeBytes = fileSizeBytes;
    }

    public String getFileChecksum() {
        return fileChecksum;
    }

    public void setFileChecksum(String fileChecksum) {
        this.fileChecksum = fileChecksum;
    }

    public String getExtractionMethod() {
        return extractionMethod;
    }

    public void setExtractionMethod(String extractionMethod) {
        this.extractionMethod = extractionMethod;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getCompileTypeId() {
        return compileTypeId;
    }

    public void setCompileTypeId(Long compileTypeId) {
        this.compileTypeId = compileTypeId;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Long getAssessmentId() {
        return assessmentId;
    }

    public void setAssessmentId(Long assessmentId) {
        this.assessmentId = assessmentId;
    }

    public Integer getAnswersImported() {
        return answersImported;
    }

    public void setAnswersImported(Integer answersImported) {
        this.answersImported = answersImported;
    }

    public Integer getFieldsExtracted() {
        return fieldsExtracted;
    }

    public void setFieldsExtracted(Integer fieldsExtracted) {
        this.fieldsExtracted = fieldsExtracted;
    }

    public Integer getExtractedTextLength() {
        return extractedTextLength;
    }

    public void setExtractedTextLength(Integer extractedTextLength) {
        this.extractedTextLength = extractedTextLength;
    }

    public String getRawText() {
        return rawText;
    }

    public void setRawText(String rawText) {
        this.rawText = rawText;
    }

    public byte[] getContent() {
        return content;
    }

    public void setContent(byte[] content) {
        this.content = content;
    }

    public String getWarnings() {
        return warnings;
    }

    public void setWarnings(String warnings) {
        this.warnings = warnings;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<DocumentImportField> getFields() {
        return fields;
    }

    public void setFields(List<DocumentImportField> fields) {
        this.fields = fields;
    }
}
