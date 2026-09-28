package it.whodas.assessment.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "assessments")
public class Assessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_id", nullable = false)
    @NotBlank(message = "Patient ID is required")
    private String patientId;

    @Column(name = "version", length = 20)
    private String version = "36-ITEM";

    @Column(name = "status", length = 20)
    private String status = "DRAFT";

    @Column(name = "mode", length = 20)
    private String mode = "SELF_ADMINISTERED";

    @Column(name = "language", length = 10)
    private String language = "it-IT";

    @Column(name = "interviewer", length = 100)
    private String interviewer;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "total_score")
    private Double totalScore;

    @Column(name = "overall_percent_disability")
    private Double overallPercentDisability;

    @Column(name = "overall_simple_score")
    private Double overallSimpleScore;

    @Column(name = "overall_complex_score")
    private Double overallComplexScore;

    @Column(name = "overall_average_score")
    private Double overallAverageScore;

    @Column(name = "total_items")
    private Integer totalItems;

    @Column(name = "answered_items")
    private Integer answeredItems;

    @Column(name = "missing_items")
    private Integer missingItems;

    @Column(name = "interpretation", length = 50)
    private String interpretation;

    @Column(name = "scored_at")
    private LocalDateTime scoredAt;

    @OneToMany(targetEntity = ItemResponse.class, fetch = FetchType.LAZY, cascade =CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "assessment_id")
    private List<ItemResponse> responses;

    /** Tipo di compilazione del questionario (FK a tab_type_compile_quest). */
    @Column(name = "compile_type_id")
    private Long compileTypeId;

    public Assessment() {}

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
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public Double getTotalScore() { return totalScore; }
    public void setTotalScore(Double totalScore) { this.totalScore = totalScore; }
    public Double getOverallPercentDisability() { return overallPercentDisability; }
    public void setOverallPercentDisability(Double overallPercentDisability) { this.overallPercentDisability = overallPercentDisability; }
    public Double getOverallSimpleScore() { return overallSimpleScore; }
    public void setOverallSimpleScore(Double overallSimpleScore) { this.overallSimpleScore = overallSimpleScore; }
    public Double getOverallComplexScore() { return overallComplexScore; }
    public void setOverallComplexScore(Double overallComplexScore) { this.overallComplexScore = overallComplexScore; }
    public Double getOverallAverageScore() { return overallAverageScore; }
    public void setOverallAverageScore(Double overallAverageScore) { this.overallAverageScore = overallAverageScore; }
    public Integer getTotalItems() { return totalItems; }
    public void setTotalItems(Integer totalItems) { this.totalItems = totalItems; }
    public Integer getAnsweredItems() { return answeredItems; }
    public void setAnsweredItems(Integer answeredItems) { this.answeredItems = answeredItems; }
    public Integer getMissingItems() { return missingItems; }
    public void setMissingItems(Integer missingItems) { this.missingItems = missingItems; }
    public String getInterpretation() { return interpretation; }
    public void setInterpretation(String interpretation) { this.interpretation = interpretation; }
    public LocalDateTime getScoredAt() { return scoredAt; }
    public void setScoredAt(LocalDateTime scoredAt) { this.scoredAt = scoredAt; }
    public List<ItemResponse> getResponses() { return responses; }
    public void setResponses(List<ItemResponse> responses) { this.responses = responses; }
    public Long getCompileTypeId() { return compileTypeId; }
    public void setCompileTypeId(Long compileTypeId) { this.compileTypeId = compileTypeId; }
}