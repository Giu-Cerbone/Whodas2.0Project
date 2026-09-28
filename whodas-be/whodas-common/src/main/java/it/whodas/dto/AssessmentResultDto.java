package it.whodas.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AssessmentResultDto {
    private Long assessmentId;
    private String patientId;
    private String patientName;
    private String version;
    private String status;
    private Integer totalItems;
    private Integer answeredItems;
    private Integer missingItems;
    private Double overallSimpleScore;
    private Double overallComplexScore;
    private Double overallAverageScore;
    private Double overallPercentDisability;
    private List<DomainScoreDto> domainScores;
    private String interpretation;

    public AssessmentResultDto() {}

    public Long getAssessmentId() { return assessmentId; }
    public void setAssessmentId(Long assessmentId) { this.assessmentId = assessmentId; }
    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getTotalItems() { return totalItems; }
    public void setTotalItems(Integer totalItems) { this.totalItems = totalItems; }
    public Integer getAnsweredItems() { return answeredItems; }
    public void setAnsweredItems(Integer answeredItems) { this.answeredItems = answeredItems; }
    public Integer getMissingItems() { return missingItems; }
    public void setMissingItems(Integer missingItems) { this.missingItems = missingItems; }
    public Double getOverallSimpleScore() { return overallSimpleScore; }
    public void setOverallSimpleScore(Double overallSimpleScore) { this.overallSimpleScore = overallSimpleScore; }
    public Double getOverallComplexScore() { return overallComplexScore; }
    public void setOverallComplexScore(Double overallComplexScore) { this.overallComplexScore = overallComplexScore; }
    public Double getOverallAverageScore() { return overallAverageScore; }
    public void setOverallAverageScore(Double overallAverageScore) { this.overallAverageScore = overallAverageScore; }
    public Double getOverallPercentDisability() { return overallPercentDisability; }
    public void setOverallPercentDisability(Double overallPercentDisability) { this.overallPercentDisability = overallPercentDisability; }
    public List<DomainScoreDto> getDomainScores() { return domainScores; }
    public void setDomainScores(List<DomainScoreDto> domainScores) { this.domainScores = domainScores; }
    public String getInterpretation() { return interpretation; }
    public void setInterpretation(String interpretation) { this.interpretation = interpretation; }
}