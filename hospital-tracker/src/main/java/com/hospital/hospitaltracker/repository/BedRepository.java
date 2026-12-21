
package com.hospital.hospitaltracker.repository;

import com.hospital.hospitaltracker.model.Bed;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BedRepository extends JpaRepository<Bed, Long> {
}
