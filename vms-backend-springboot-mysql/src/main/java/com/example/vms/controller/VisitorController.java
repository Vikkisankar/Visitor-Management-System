package com.example.vms.controller;

import com.example.vms.entity.Visitor;
import com.example.vms.repository.VisitorRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/visitors")
public class VisitorController {
    private final VisitorRepository repo;
    public VisitorController(VisitorRepository repo){ this.repo = repo; }
    @GetMapping public List<Visitor> list(){ return repo.findAll(); }
}
