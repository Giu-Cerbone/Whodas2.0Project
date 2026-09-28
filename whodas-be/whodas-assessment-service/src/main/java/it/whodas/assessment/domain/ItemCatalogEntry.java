package it.whodas.assessment.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.Immutable;

/**
 * Vista in sola lettura di questionnaire_items.
 *
 * Il item_responses.domain deve essere valorizzato perche' il calcolo del
 * punteggio raggruppa le risposte per dominio. Fidarsi del solo client non
 * e' sufficiente (il DTO non lo rendeva obbligatorio), quindi il servizio
 * assessment legge il dominio canonico direttamente dal catalogo: i due
 * microservizi condividono lo stesso schema.
 */
@Entity
@Immutable
@Table(name = "questionnaire_items")
public class ItemCatalogEntry {

    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "item_code")
    private String itemCode;

    @Column(name = "domain")
    private String domain;

    @Column(name = "domain_label")
    private String domainLabel;

    @Column(name = "domain_label_it")
    private String domainLabelIt;

    @Column(name = "question_text_it", columnDefinition = "TEXT")
    private String questionTextIt;

    @Column(name = "order_num")
    private Integer orderNum;

    public Long getId() { return id; }
    public String getItemCode() { return itemCode; }
    public String getDomain() { return domain; }
    public String getDomainLabel() { return domainLabel; }
    public String getDomainLabelIt() { return domainLabelIt; }
    public String getQuestionTextIt() { return questionTextIt; }
    public Integer getOrderNum() { return orderNum; }
}
