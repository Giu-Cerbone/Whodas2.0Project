package it.whodas.assessment.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.Immutable;

import java.time.LocalDate;

/**
 * Vista in sola lettura di patients, usata solo per comporre
 * AssessmentResultDto.patientName. Stesso schema condiviso dei microservizi.
 */
@Entity
@Immutable
@Table(name = "patients")
public class PatientReference {

    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "fiscal_code")
    private String fiscalCode;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "gender")
    private String gender;

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getFiscalCode() { return fiscalCode; }
    public LocalDate getBirthDate() { return birthDate; }
    public String getGender() { return gender; }

    public String getFullName() {
        if (firstName == null && lastName == null) {
            return null;
        }
        return (firstName == null ? "" : firstName + " ") + (lastName == null ? "" : lastName).trim();
    }
}
