package it.whodas.certificate.rest;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import it.whodas.common.dto.CertificateDto;
import it.whodas.certificate.service.CertificateService;

@RestController
@RequestMapping("/api/v1/certificates")
@CrossOrigin(origins = "http://localhost:4200")
public class CertificateController {

    private final CertificateService service;

    public CertificateController(CertificateService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<CertificateDto>> getAllCertificates() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CertificateDto> getCertificate(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/number/{certificateNumber}")
    public ResponseEntity<CertificateDto> getCertificateByNumber(@PathVariable String certificateNumber) {
        return ResponseEntity.ok(service.findByCertificateNumber(certificateNumber));
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<CertificateDto>> getCertificatesByPatient(@PathVariable String patientId) {
        return ResponseEntity.ok(service.findByPatientId(patientId));
    }

    @GetMapping("/assessment/{assessmentId}")
    public ResponseEntity<List<CertificateDto>> getCertificatesByAssessment(@PathVariable Long assessmentId) {
        return ResponseEntity.ok(service.findByAssessmentId(assessmentId));
    }

    @PostMapping
    public ResponseEntity<CertificateDto> createCertificate(@Valid @RequestBody CertificateDto dto) {
        return ResponseEntity.status(201).body(service.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CertificateDto> updateCertificate(@PathVariable Long id, @Valid @RequestBody CertificateDto dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCertificate(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}