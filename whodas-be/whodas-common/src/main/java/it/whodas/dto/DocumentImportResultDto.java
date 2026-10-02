package it.whodas.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.List;

/** Esito completo di un import di documento WHODAS 2.0. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DocumentImportResultDto {
    private Long importId;
    private String fileName;
    private String fileType;
    private long fileSizeBytes;
    private String extractionMethod;
    private String status;
    private Long compileTypeId;
    private ImportedPatientDto patient;
    private ImportedAssessmentDto assessment;
    private List<ExtractedFieldDto> fields;
    private List<ExtractedItemDto> items;
    private List<String> warnings;
    private int extractedTextLength;
    private LocalDateTime createdAt;
    private String downloadUrl;

    public DocumentImportResultDto() {}

    public Long getImportId() { return importId; }
    public void setImportId(Long importId) { this.importId = importId; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }
    public long getFileSizeBytes() { return fileSizeBytes; }
    public void setFileSizeBytes(long fileSizeBytes) { this.fileSizeBytes = fileSizeBytes; }
    public String getExtractionMethod() { return extractionMethod; }
    public void setExtractionMethod(String extractionMethod) { this.extractionMethod = extractionMethod; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getCompileTypeId() { return compileTypeId; }
    public void setCompileTypeId(Long compileTypeId) { this.compileTypeId = compileTypeId; }
    public ImportedPatientDto getPatient() { return patient; }
    public void setPatient(ImportedPatientDto patient) { this.patient = patient; }
    public ImportedAssessmentDto getAssessment() { return assessment; }
    public void setAssessment(ImportedAssessmentDto assessment) { this.assessment = assessment; }
    public List<ExtractedFieldDto> getFields() { return fields; }
    public void setFields(List<ExtractedFieldDto> fields) { this.fields = fields; }
    public List<ExtractedItemDto> getItems() { return items; }
    public void setItems(List<ExtractedItemDto> items) { this.items = items; }
    public List<String> getWarnings() { return warnings; }
    public void setWarnings(List<String> warnings) { this.warnings = warnings; }
    public int getExtractedTextLength() { return extractedTextLength; }
    public void setExtractedTextLength(int extractedTextLength) { this.extractedTextLength = extractedTextLength; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getDownloadUrl() { return downloadUrl; }
    public void setDownloadUrl(String downloadUrl) { this.downloadUrl = downloadUrl; }
}