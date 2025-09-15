package com.example.vms.controller;

import com.example.vms.entity.Visit;
import com.example.vms.service.VisitService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final VisitService service;
    public ReportController(VisitService service){ this.service = service; }

    @GetMapping("/visitors")
    public List<Visit> visitors(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) String type
    ){
        return service.report(from, to, companyId, type);
    }
}
