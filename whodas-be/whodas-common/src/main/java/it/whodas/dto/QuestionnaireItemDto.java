package it.whodas.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class QuestionnaireItemDto {

    /** item_code nell'entita QuestionnaireItem. */
    private String code;
    /** question_text nell'entita QuestionnaireItem. */
    @NotBlank(message = "Question text is required")
    private String text;
    private String domain;
    private String domainLabel;
    private String domainLabelIt;
    private String questionTextIt;
    private String icfCode;
    private String itemGroup;
    private Integer orderNum;
    private String responseType;

    public QuestionnaireItemDto() {}

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }
    public String getDomainLabel() { return domainLabel; }
    public void setDomainLabel(String domainLabel) { this.domainLabel = domainLabel; }
    public String getDomainLabelIt() { return domainLabelIt; }
    public void setDomainLabelIt(String domainLabelIt) { this.domainLabelIt = domainLabelIt; }
    public String getQuestionTextIt() { return questionTextIt; }
    public void setQuestionTextIt(String questionTextIt) { this.questionTextIt = questionTextIt; }
    public String getIcfCode() { return icfCode; }
    public void setIcfCode(String icfCode) { this.icfCode = icfCode; }
    public String getItemGroup() { return itemGroup; }
    public void setItemGroup(String itemGroup) { this.itemGroup = itemGroup; }
    public Integer getOrderNum() { return orderNum; }
    public void setOrderNum(Integer orderNum) { this.orderNum = orderNum; }
    public String getResponseType() { return responseType; }
    public void setResponseType(String responseType) { this.responseType = responseType; }
}
