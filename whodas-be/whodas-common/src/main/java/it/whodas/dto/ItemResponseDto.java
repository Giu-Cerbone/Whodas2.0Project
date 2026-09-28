package it.whodas.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ItemResponseDto {

    private String itemCode;
    /** Opzionale: se assente il dominio viene risolto dal server da questionnaire_items. */
    private String domain;
    @Min(value = 0, message = "Score must be between 0 and 4")
    @Max(value = 4, message = "Score must be between 0 and 4")
    private Integer score;
    private Integer days;
    private String note;

    public ItemResponseDto() {}

    public ItemResponseDto(String itemCode, Integer score, Integer days, String note) {
        this.itemCode = itemCode;
        this.score = score;
        this.days = days;
        this.note = note;
    }

    public String getItemCode() { return itemCode; }
    public void setItemCode(String itemCode) { this.itemCode = itemCode; }
    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public Integer getDays() { return days; }
    public void setDays(Integer days) { this.days = days; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
