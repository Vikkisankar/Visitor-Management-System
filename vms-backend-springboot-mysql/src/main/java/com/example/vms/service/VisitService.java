package com.example.vms.service;

import com.example.vms.dto.PreRegisterRequest;
import com.example.vms.dto.VisitCreateRequest;
import com.example.vms.entity.Visit;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface VisitService {
    Visit createVisit(VisitCreateRequest req, MultipartFile photo);
    Visit preregister(PreRegisterRequest req, MultipartFile photo);
    Visit approve(Long id);
    Visit checkIn(Long id);
    Visit checkOut(Long id);
    List<Visit> listAll();
    Map<String, Object> dashboardSummary();
    List<Visit> report(LocalDate from, LocalDate to, Long companyId, String type);
}
