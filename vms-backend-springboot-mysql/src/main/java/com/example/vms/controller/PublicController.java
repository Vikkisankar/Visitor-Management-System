package com.example.vms.controller;

import com.example.vms.dto.PreRegisterRequest;
import com.example.vms.entity.Visit;
import com.example.vms.service.VisitService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class PublicController {
    private final VisitService visitService;
    public PublicController(VisitService visitService){ this.visitService = visitService; }

    @PostMapping(value="/pre-register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> preregister(@RequestPart("payload") PreRegisterRequest payload,
                                           @RequestPart(value = "photo", required = false) MultipartFile photo){
        Visit v = visitService.preregister(payload, photo);
        return Map.of("visitId", v.getId(), "passCode", v.getPassCode());
    }
}
