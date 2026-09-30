package it.whodas.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * DTO per la tabella tab_type_compile_quest.
 *
 * Trasferisce al front-end le informazioni sui tipi di compilazione
 * del questionario WHODAS 2.0: descrizione, specifica descrizione e note aggiuntive.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TypeCompileQuestDto {

    private Long id;
    private String descType;
    private String specificDesc;
    private String additionalNotes;

    public TypeCompileQuestDto() {}

    public TypeCompileQuestDto(Long id, String descType, String specificDesc, String additionalNotes) {
        this.id = id;
        this.descType = descType;
        this.specificDesc = specificDesc;
        this.additionalNotes = additionalNotes;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDescType() { return descType; }
    public void setDescType(String descType) { this.descType = descType; }
    public String getSpecificDesc() { return specificDesc; }
    public void setSpecificDesc(String specificDesc) { this.specificDesc = specificDesc; }
    public String getAdditionalNotes() { return additionalNotes; }
    public void setAdditionalNotes(String additionalNotes) { this.additionalNotes = additionalNotes; }
}