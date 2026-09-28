package it.whodas.certificate.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "certificate_domain_scores")
public class CertificateDomainScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "domain", length = 50)
    private String domain;

    @Column(name = "domain_label", length = 100)
    private String domainLabel;

    @Column(name = "domain_label_it", length = 100)
    private String domainLabelIt;

    @Column(name = "item_count")
    private Integer itemCount;

    @Column(name = "raw_score")
    private Integer rawScore;

    @Column(name = "average_score")
    private Double averageScore;

    @Column(name = "simple_score")
    private Double simpleScore;

    @Column(name = "complex_score")
    private Double complexScore;

    @Column(name = "percent_disability")
    private Double percentDisability;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "certificate_id", nullable = false)
    @JsonIgnore
    private Certificate certificate;

    public CertificateDomainScore() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }
    public String getDomainLabel() { return domainLabel; }
    public void setDomainLabel(String domainLabel) { this.domainLabel = domainLabel; }
    public String getDomainLabelIt() { return domainLabelIt; }
    public void setDomainLabelIt(String domainLabelIt) { this.domainLabelIt = domainLabelIt; }
    public Integer getItemCount() { return itemCount; }
    public void setItemCount(Integer itemCount) { this.itemCount = itemCount; }
    public Integer getRawScore() { return rawScore; }
    public void setRawScore(Integer rawScore) { this.rawScore = rawScore; }
    public Double getAverageScore() { return averageScore; }
    public void setAverageScore(Double averageScore) { this.averageScore = averageScore; }
    public Double getSimpleScore() { return simpleScore; }
    public void setSimpleScore(Double simpleScore) { this.simpleScore = simpleScore; }
    public Double getComplexScore() { return complexScore; }
    public void setComplexScore(Double complexScore) { this.complexScore = complexScore; }
    public Double getPercentDisability() { return percentDisability; }
    public void setPercentDisability(Double percentDisability) { this.percentDisability = percentDisability; }

    @JsonIgnore
    public Certificate getCertificate() { return certificate; }
    public void setCertificate(Certificate certificate) { this.certificate = certificate; }
}
