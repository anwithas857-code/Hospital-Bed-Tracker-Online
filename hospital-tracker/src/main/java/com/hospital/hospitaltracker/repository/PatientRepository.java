
package com.hospital.hospitaltracker.repository;

import com.hospital.hospitaltracker.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Long> {
}
