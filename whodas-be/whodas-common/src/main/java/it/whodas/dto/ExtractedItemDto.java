package it.whodas.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Singolo item WHODAS 2.0 riconosciuto nel documento importato. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExtractedItemDto {
    private String itemCode;
    private String domain;
    private String domainLabelIt;
    private String questionTextIt;
    private String rawValue;
    private Integer score;
    private double confidence;
    private String source;
    private String note;
    private Integer days;

    public ExtractedItemDto() {}

    public String getItemCode() { return itemCode; }
    public void setItemCode(String itemCode) { this.itemCode = itemCode; }
    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }
    public String getDomainLabelIt() { return domainLabelIt; }
    public void setDomainLabelIt(String domainLabelIt) { this.domainLabelIt = domainLabelIt; }
    public String getQuestionTextIt() { return questionTextIt; }
    public void setQuestionTextIt(String questionTextIt) { this.questionTextIt = questionTextIt; }
    public String getRawValue() { return rawValue; }
    public void setRawValue(String rawValue) { this.rawValue = rawValue; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public double getConfidence() { return confidence; }
    public void setConfidence(double confidence) { this.confidence = confidence; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public Integer getDays() { return days; }
    public void setDays(Integer days) { this.days = days; }
}