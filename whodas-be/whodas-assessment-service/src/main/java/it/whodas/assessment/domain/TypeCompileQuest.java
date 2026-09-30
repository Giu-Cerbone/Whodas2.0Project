package it.whodas.assessment.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entity per la tabella tab_type_compile_quest.
 *
 * Rappresenta le tre modalità di compilazione del questionario WHODAS 2.0:
 * - Autosomministrato
 * - Somministrato da un intervistatore
 * - Proxy
 */
@Entity
@Table(name = "tab_type_compile_quest")
public class TypeCompileQuest {

    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "desc_type", nullable = false, length = 100)
    private String descType;

    @Column(name = "specific_desc", columnDefinition = "TEXT")
    private String specificDesc;

    @Column(name = "additional_notes", columnDefinition = "TEXT")
    private String additionalNotes;

    public TypeCompileQuest() {}

    public TypeCompileQuest(Long id, String descType, String specificDesc, String additionalNotes) {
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