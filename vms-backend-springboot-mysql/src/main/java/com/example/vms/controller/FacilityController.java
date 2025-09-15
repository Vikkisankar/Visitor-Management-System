
package com.example.vms.controller;

import com.example.vms.entity.Facility;
import com.example.vms.repository.FacilityRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/facilities")
public class FacilityController {
    private final FacilityRepository repo;

    public FacilityController(FacilityRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Facility> getFacilities() {
        return repo.findAll();
    }
}
