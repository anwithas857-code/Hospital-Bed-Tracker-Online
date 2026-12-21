
package com.hospital.hospitaltracker.controller;

import com.hospital.hospitaltracker.model.Patient;
import com.hospital.hospitaltracker.model.Bed;
import com.hospital.hospitaltracker.repository.PatientRepository;
import com.hospital.hospitaltracker.repository.BedRepository;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientRepository patientRepository;
    private final BedRepository bedRepository;

    public PatientController(PatientRepository patientRepository,
                             BedRepository bedRepository) {
        this.patientRepository = patientRepository;
        this.bedRepository = bedRepository;
    }

    @GetMapping
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> admitPatient(@RequestBody Patient patient) {

        Bed bed = bedRepository.findById(patient.getBedId())
                .orElse(null);

        if (bed == null) {
            return ResponseEntity.badRequest()
                    .body("Bed not found!");
        }

        if (!"Available".equalsIgnoreCase(bed.getStatus())) {
            return ResponseEntity.badRequest()
                    .body("This bed is already occupied!");
        }

        bed.setStatus("Occupied");
        bedRepository.save(bed);

        patient.setAdmissionDate(LocalDate.now());
        patient.setStatus("Admitted");

        return ResponseEntity.ok(patientRepository.save(patient));
    }

    @PutMapping("/{id}/discharge")
    public ResponseEntity<?> dischargePatient(@PathVariable Long id) {

        Patient patient = patientRepository.findById(id)
                .orElse(null);

        if (patient == null) {
            return ResponseEntity.notFound().build();
        }

        Bed bed = bedRepository.findById(patient.getBedId())
                .orElse(null);

        if (bed != null) {
            bed.setStatus("Available");
            bedRepository.save(bed);
        }

        patient.setStatus("Discharged");

        return ResponseEntity.ok(patientRepository.save(patient));
    }
}
