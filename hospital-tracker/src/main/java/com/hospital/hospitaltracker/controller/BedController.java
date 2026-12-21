
package com.hospital.hospitaltracker.controller;

import com.hospital.hospitaltracker.model.Bed;
import com.hospital.hospitaltracker.repository.BedRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/beds")
public class BedController {

    private final BedRepository bedRepository;

    public BedController(BedRepository bedRepository) {
        this.bedRepository = bedRepository;
    }

    @GetMapping
    public List<Bed> getAllBeds() {
        return bedRepository.findAll();
    }

    @GetMapping("/available")
    public List<Bed> getAvailableBeds() {
        return bedRepository.findAll()
                .stream()
                .filter(bed -> "Available".equalsIgnoreCase(bed.getStatus()))
                .toList();
    }
    @GetMapping("/occupied")
public List<Bed> getOccupiedBeds() {
    return bedRepository.findAll()
            .stream()
            .filter(bed -> "Occupied".equalsIgnoreCase(bed.getStatus()))
            .toList();
}

    @PostMapping
    public Bed addBed(@RequestBody Bed bed) {
        return bedRepository.save(bed);
    }
}
