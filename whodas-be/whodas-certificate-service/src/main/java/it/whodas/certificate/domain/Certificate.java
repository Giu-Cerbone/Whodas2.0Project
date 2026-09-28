package it.whodas.certificate.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "certificates")
public class Certificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "certificate_number", nullable = false, unique = true, length = 50)
    @NotBlank(message = "Certificate number is required")
    private String certificateNumber;

    @Column(name = "assessment_id", nullable = false)
    private Long assessmentId;

    @Column(name = "patient_id", nullable = false)
    private String patientId;

    @Column(name = "patient_name", nullable = false, length = 200)
    @NotBlank(message = "Patient name is required")
    private String patientName;

    @Column(name = "issue_date", nullable = false)
    private LocalDateTime issueDate;

    @Column(name = "valid_until")
    private LocalDateTime validUntil;

    @Column(name = "status", length = 20)
    private String status = "ISSUED";

    @Column(name = "overall_percent_disability")
    private Double overallPercentDisability;

    @Column(name = "overall_complex_score")
    private Double overallComplexScore;

    @Column(name = "certifying_body", length = 200)
    private String certifyingBody;

    @Column(name = "doctor_name", length = 100)
    private String doctorName;

    @Column(name = "doctor_license", length = 50)
    private String doctorLicense;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "certificate", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CertificateDomainScore> domainScores;

    public Certificate() {}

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
    public LocalDateTime getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDateTime issueDate) { this.issueDate = issueDate; }
    public LocalDateTime getValidUntil() { return validUntil; }
    public void setValidUntil(LocalDateTime validUntil) { this.validUntil = validUntil; }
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
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public List<CertificateDomainScore> getDomainScores() { return domainScores; }
    public void setDomainScores(List<CertificateDomainScore> domainScores) { this.domainScores = domainScores; }
}