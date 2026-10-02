package it.whodas.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Metadati di un modello di documento WHODAS 2.0 disponibile per il download. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DocumentTemplateDto {
    private String code;
    private String label;
    private String description;
    private int itemCount;
    private String language;

    public DocumentTemplateDto() {}

    public DocumentTemplateDto(String code, String label, String description, int itemCount, String language) {
        this.code = code;
        this.label = label;
        this.description = description;
        this.itemCount = itemCount;
        this.language = language;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getItemCount() { return itemCount; }
    public void setItemCount(int itemCount) { this.itemCount = itemCount; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
}