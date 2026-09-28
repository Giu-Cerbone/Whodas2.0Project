package it.whodas.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class CertificateDto {
    private Long id;
    private String certificateNumber;
    private Long assessmentId;
    private String patientId;
    private String patientName;
    private String issueDate;
    private String validUntil;
    private String status;
    private Double overallPercentDisability;
    private Double overallComplexScore;
    private String certifyingBody;
    private String doctorName;
    private String doctorLicense;
    private String notes;
    private List<DomainScoreDto> domainScores;

    public CertificateDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCertificateNumber() { return certificateNumber; }
    public void setCertificateNumber(String certificateNumber) { this.certificateNumber = certificateNumber; }
    public Long getAssessmentId() { return assessmentId; }
    public void setAssessmentId(Long assessmentId) { this.assessmentId = assessmentId; }
    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public String getIssueDate() { return issueDate; }
    public void setIssueDate(String issueDate) { this.issueDate = issueDate; }
    public String getValidUntil() { return validUntil; }
    public void setValidUntil(String validUntil) { this.validUntil = validUntil; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Double getOverallPercentDisability() { return overallPercentDisability; }
    public void setOverallPercentDisability(Double overallPercentDisability) { this.overallPercentDisability = overallPercentDisability; }
    public Double getOverallComplexScore() { return overallComplexScore; }
    public void setOverallComplexScore(Double overallComplexScore) { this.overallComplexScore = overallComplexScore; }
    public String getCertifyingBody() { return certifyingBody; }
    public void setCertifyingBody(String certifyingBody) { this.certifyingBody = certifyingBody; }
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    public String getDoctorLicense() { return doctorLicense; }
    public void setDoctorLicense(String doctorLicense) { this.doctorLicense = doctorLicense; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public List<DomainScoreDto> getDomainScores() { return domainScores; }
    public void setDomainScores(List<DomainScoreDto> domainScores) { this.domainScores = domainScores; }
}