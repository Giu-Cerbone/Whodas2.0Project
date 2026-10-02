package it.whodas.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Esito della creazione/aggiornamento dell'assessment derivato dall'import. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ImportedAssessmentDto {
    private Long id;
    private String status;
    private Double overallPercentDisability;
    private String interpretation;
    private int answersImported;
    private boolean created;

    public ImportedAssessmentDto() {}

    public ImportedAssessmentDto(Long id, String status, Double overallPercentDisability, String interpretation, int answersImported, boolean created) {
        this.id = id;
        this.status = status;
        this.overallPercentDisability = overallPercentDisability;
        this.interpretation = interpretation;
        this.answersImported = answersImported;
        this.created = created;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Double getOverallPercentDisability() { return overallPercentDisability; }
    public void setOverallPercentDisability(Double overallPercentDisability) { this.overallPercentDisability = overallPercentDisability; }
    public String getInterpretation() { return interpretation; }
    public void setInterpretation(String interpretation) { this.interpretation = interpretation; }
    public int getAnswersImported() { return answersImported; }
    public void setAnswersImported(int answersImported) { this.answersImported = answersImported; }
    public boolean isCreated() { return created; }
    public void setCreated(boolean created) { this.created = created; }
}