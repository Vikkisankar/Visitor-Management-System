package com.example.vms.controller;

import com.example.vms.entity.Company;
import com.example.vms.repository.CompanyRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {
    private final CompanyRepository repo;
    public CompanyController(CompanyRepository repo){ this.repo = repo; }

    @GetMapping public List<Company> list(){ return repo.findAll(); }
    @PostMapping public Company create(@RequestBody Company c){ return repo.save(c); }
}
