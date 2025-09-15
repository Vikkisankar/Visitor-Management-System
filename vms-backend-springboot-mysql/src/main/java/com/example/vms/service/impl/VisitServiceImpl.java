package com.example.vms.service.impl;

import com.example.vms.dto.PreRegisterRequest;
import com.example.vms.dto.VisitCreateRequest;
import com.example.vms.entity.Company;
import com.example.vms.entity.Visit;
import com.example.vms.entity.Visitor;
import com.example.vms.enums.VisitStatus;
import com.example.vms.enums.VisitorType;
import com.example.vms.repository.CompanyRepository;
import com.example.vms.repository.VisitRepository;
import com.example.vms.repository.VisitorRepository;
import com.example.vms.service.EmailService;
import com.example.vms.service.FileStorageService;
import com.example.vms.service.VisitService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class VisitServiceImpl implements VisitService {

    private final VisitRepository visitRepo;
    private final VisitorRepository visitorRepo;
    private final CompanyRepository companyRepo;
    private final EmailService emailService;
    private final FileStorageService fileStorageService;

    public VisitServiceImpl(VisitRepository visitRepo, VisitorRepository visitorRepo, CompanyRepository companyRepo, EmailService emailService, FileStorageService fileStorageService) {
        this.visitRepo = visitRepo;
        this.visitorRepo = visitorRepo;
        this.companyRepo = companyRepo;
        this.emailService = emailService;
        this.fileStorageService = fileStorageService;
    }

    private String genPass() {
        return UUID.randomUUID().toString().substring(0,8).toUpperCase();
    }

    @Override
    public Visit createVisit(VisitCreateRequest req, MultipartFile photo) {
        Company company = companyRepo.findById(req.getCompanyId()).orElseThrow();
        String photoPath = fileStorageService.saveVisitorPhoto(photo);
        Visitor visitor = Visitor.builder()
                .name(req.getVisitorName()).email(req.getVisitorEmail()).phone(req.getVisitorPhone())
                .idProofType(req.getIdProofType()).idProofNumber(req.getIdProofNumber())
                .photoPath(photoPath).build();
        Visit visit = Visit.builder()
                .visitor(visitor)
                .visitingCompany(company)
                .visitingPerson(req.getVisitingPerson())
                .type(Optional.ofNullable(req.getType()).orElse(VisitorType.NORMAL))
                .requestedAt(LocalDateTime.now())
                .status(VisitStatus.PENDING_APPROVAL)
                .passCode(genPass())
                .build();
        visit = visitRepo.save(visit);
        // notify host & visitor
        String subject = "New Visit Request - Pass " + visit.getPassCode();
        String body = "Visitor: " + visitor.getName() + "\nCompany: " + company.getName() + "\nHost: " + visit.getVisitingPerson() + "\nPass: " + visit.getPassCode();
        if (visitor.getEmail()!=null) emailService.send(visitor.getEmail(), subject, body);
        emailService.send(visit.getVisitingPerson(), subject, body);
        return visit;
    }

    @Override
    public Visit preregister(PreRegisterRequest req, MultipartFile photo) {
        VisitCreateRequest v = new VisitCreateRequest();
        v.setVisitorName(req.getVisitorName());
        v.setVisitorEmail(req.getVisitorEmail());
        v.setVisitorPhone(req.getVisitorPhone());
        v.setIdProofType(req.getIdProofType());
        v.setIdProofNumber(req.getIdProofNumber());
        v.setCompanyId(req.getCompanyId());
        v.setVisitingPerson(req.getVisitingPerson());
        v.setType(req.getType());
        return createVisit(v, photo);
    }

    @Override
    public Visit approve(Long id) {
        Visit visit = visitRepo.findById(id).orElseThrow();
        visit.setStatus(VisitStatus.APPROVED);
        visit.setApprovedAt(LocalDateTime.now());
        return visit;
    }

    @Override
    public Visit checkIn(Long id) {
        Visit visit = visitRepo.findById(id).orElseThrow();
        visit.setStatus(VisitStatus.CHECKED_IN);
        visit.setCheckInAt(LocalDateTime.now());
        return visit;
    }

    @Override
    public Visit checkOut(Long id) {
        Visit visit = visitRepo.findById(id).orElseThrow();
        visit.setStatus(VisitStatus.CHECKED_OUT);
        visit.setCheckOutAt(LocalDateTime.now());
        return visit;
    }

    @Override
    public List<Visit> listAll() {
        return visitRepo.findAll();
    }

    @Override
    public Map<String, Object> dashboardSummary() {
        Map<String,Object> m = new LinkedHashMap<>();
        Map<String, Long> byCompany = new LinkedHashMap<>();
        for(Object[] row : visitRepo.countByCompany()){
            byCompany.put((String)row[0], (Long)row[1]);
        }
        Map<String, Long> byType = new LinkedHashMap<>();
        for(Object[] row : visitRepo.countByType()){
            byType.put(row[0].toString(), (Long)row[1]);
        }
        m.put("byCompany", byCompany);
        m.put("byType", byType);
        m.put("total", (long) visitRepo.count());
        return m;
    }

    @Override
    public List<Visit> report(LocalDate from, LocalDate to, Long companyId, String type) {
        List<Visit> all = visitRepo.findAll();
        List<Visit> out = new ArrayList<>();
        for(Visit v : all){
            boolean ok = true;
            if(from != null && (v.getRequestedAt()==null || v.getRequestedAt().toLocalDate().isBefore(from))) ok=false;
            if(to != null && (v.getRequestedAt()==null || v.getRequestedAt().toLocalDate().isAfter(to))) ok=false;
            if(companyId != null && (v.getVisitingCompany()==null || !Objects.equals(v.getVisitingCompany().getId(), companyId))) ok=false;
            if(type != null) {
                try {
                    if(v.getType()==null || v.getType()!=VisitorType.valueOf(type)) ok=false;
                } catch (Exception ignored){ ok=false; }
            }
            if(ok) out.add(v);
        }
        return out;
    }
}
