package it.whodas.questionnaire.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "questionnaire_items")
public class QuestionnaireItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "item_code", nullable = false, unique = true, length = 20)
    @NotBlank(message = "Item code is required")
    private String itemCode;

    @Column(name = "domain", nullable = false, length = 50)
    @NotBlank(message = "Domain is required")
    private String domain;

    @Column(name = "domain_label", length = 100)
    private String domainLabel;

    @Column(name = "domain_label_it", length = 100)
    private String domainLabelIt;

    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    @NotBlank(message = "Question text is required")
    private String questionText;

    @Column(name = "question_text_it", columnDefinition = "TEXT")
    private String questionTextIt;

    @Column(name = "icf_code", length = 50)
    private String icfCode;

    @Column(name = "item_group", length = 50)
    private String itemGroup;

    @Column(name = "order_num")
    private Integer orderNum;

    @Column(name = "response_type", length = 20)
    private String responseType = "LIKERT_5";

    public QuestionnaireItem() {}

    public QuestionnaireItem(String itemCode, String domain, String questionText, String domainLabel, String domainLabelIt, String icfCode, String itemGroup, Integer orderNum) {
        this.itemCode = itemCode;
        this.domain = domain;
        this.questionText = questionText;
        this.domainLabel = domainLabel;
        this.domainLabelIt = domainLabelIt;
        this.icfCode = icfCode;
        this.itemGroup = itemGroup;
        this.orderNum = orderNum;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getItemCode() { return itemCode; }
    public void setItemCode(String itemCode) { this.itemCode = itemCode; }
    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }
    public String getDomainLabel() { return domainLabel; }
    public void setDomainLabel(String domainLabel) { this.domainLabel = domainLabel; }
    public String getDomainLabelIt() { return domainLabelIt; }
    public void setDomainLabelIt(String domainLabelIt) { this.domainLabelIt = domainLabelIt; }
    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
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