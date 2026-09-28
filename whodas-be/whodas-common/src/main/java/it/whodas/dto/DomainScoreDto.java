package it.whodas.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class DomainScoreDto {
    private String domain;
    private String domainLabel;
    private String domainLabelIt;
    private Integer itemCount;
    private Integer rawScore;
    private Double averageScore;
    private Double simpleScore;
    private Double complexScore;
    private Double percentDisability;

    public DomainScoreDto() {}

    public DomainScoreDto(String domain, String domainLabel, String domainLabelIt, Integer itemCount, Integer rawScore, Double averageScore, Double simpleScore, Double complexScore, Double percentDisability) {
        this.domain = domain;
        this.domainLabel = domainLabel;
        this.domainLabelIt = domainLabelIt;
        this.itemCount = itemCount;
        this.rawScore = rawScore;
        this.averageScore = averageScore;
        this.simpleScore = simpleScore;
        this.complexScore = complexScore;
        this.percentDisability = percentDisability;
    }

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
}