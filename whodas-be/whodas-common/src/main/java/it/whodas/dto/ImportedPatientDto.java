package it.whodas.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Paziente riconosciuto nel documento, con indicazione se e' stato creato o riusato. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ImportedPatientDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String fiscalCode;
    private boolean created;

    public ImportedPatientDto() {}

    public ImportedPatientDto(Long id, String firstName, String lastName, String fiscalCode, boolean created) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.fiscalCode = fiscalCode;
        this.created = created;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getFiscalCode() { return fiscalCode; }
    public void setFiscalCode(String fiscalCode) { this.fiscalCode = fiscalCode; }
    public boolean isCreated() { return created; }
    public void setCreated(boolean created) { this.created = created; }

    public String getFullName() {
        if (firstName == null && lastName == null) {
            return null;
        }
        return (firstName == null ? "" : firstName) + " " + (lastName == null ? "" : lastName);
    }
}