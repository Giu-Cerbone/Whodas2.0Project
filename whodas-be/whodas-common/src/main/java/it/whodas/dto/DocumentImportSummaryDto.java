package it.whodas.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;

/** Riga di riepilogo di un import, usata nelle liste paginate. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DocumentImportSummaryDto {
    private Long id;
    private String fileName;
    private String fileType;
    private String extractionMethod;
    private String status;
    private String patientId;
    private String patientName;
    private Long assessmentId;
    private int answersImported;
    private long fileSizeBytes;
    private LocalDateTime createdAt;

    public DocumentImportSummaryDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }
    public String getExtractionMethod() { return extractionMethod; }
    public void setExtractionMethod(String extractionMethod) { this.extractionMethod = extractionMethod; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public Long getAssessmentId() { return assessmentId; }
    public void setAssessmentId(Long assessmentId) { this.assessmentId = assessmentId; }
    public int getAnswersImported() { return answersImported; }
    public void setAnswersImported(int answersImported) { this.answersImported = answersImported; }
    public long getFileSizeBytes() { return fileSizeBytes; }
    public void setFileSizeBytes(long fileSizeBytes) { this.fileSizeBytes = fileSizeBytes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}