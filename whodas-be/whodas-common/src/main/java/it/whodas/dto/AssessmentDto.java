package it.whodas.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AssessmentDto {
    private Long id;
    @NotBlank(message = "Patient ID is required")
    private String patientId;
    private String version;
    private String status;
    private String mode;
    private String language;
    private String interviewer;
    private String notes;
    private List<ItemResponseDto> responses;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime completedAt;
    /** ID del tipo di compilazione (tab_type_compile_quest). */
    private Long compileTypeId;

    public AssessmentDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public String getInterviewer() { return interviewer; }
    public void setInterviewer(String interviewer) { this.interviewer = interviewer; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public List<ItemResponseDto> getResponses() { return responses; }
    public void setResponses(List<ItemResponseDto> responses) { this.responses = responses; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public Long getCompileTypeId() { return compileTypeId; }
    public void setCompileTypeId(Long compileTypeId) { this.compileTypeId = compileTypeId; }
}