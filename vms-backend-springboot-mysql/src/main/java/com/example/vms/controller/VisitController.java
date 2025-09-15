package com.example.vms.controller;

import com.example.vms.entity.Visit;
import com.example.vms.enums.VisitStatus;
import com.example.vms.enums.VisitorType;
import com.example.vms.repository.VisitRepository;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Image;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/visits")
public class VisitController {

    @Autowired
    private VisitRepository visitRepository;

    private String buildFileUrl(String path) {
        if (path == null) return null;
        return "http://localhost:8080" + path;
    }

    // ✅ Dashboard summary
    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        Map<String, Object> summary = new HashMap<>();
        long totalVisits = visitRepository.count();
        long activeVisits = visitRepository.countByStatus(VisitStatus.CHECKED_IN);
        long pendingVisits = visitRepository.countByStatus(VisitStatus.PENDING_APPROVAL);
        long completedVisits = visitRepository.countByStatus(VisitStatus.CHECKED_OUT);

        summary.put("totalVisits", totalVisits);
        summary.put("activeVisits", activeVisits);
        summary.put("pendingVisits", pendingVisits);
        summary.put("completedVisits", completedVisits);

        List<Object[]> companyStats = visitRepository.countByCompany();
        Map<String, Long> companyData = new HashMap<>();
        for (Object[] row : companyStats) {
            companyData.put((String) row[0], (Long) row[1]);
        }
        summary.put("visitsByCompany", companyData);

        List<Object[]> typeStats = visitRepository.countByType();
        Map<String, Long> typeData = new HashMap<>();
        for (Object[] row : typeStats) {
            typeData.put(row[0].toString(), (Long) row[1]);
        }
        summary.put("visitsByType", typeData);

        return summary;
    }

    // ✅ Get all visits
    @GetMapping
    public List<Visit> getAllVisits() {
        List<Visit> visits = visitRepository.findAll();
        for (Visit v : visits) {
            if (v.getVisitor() != null && v.getVisitor().getPhotoPath() != null) {
                v.getVisitor().setPhotoPath(buildFileUrl(v.getVisitor().getPhotoPath()));
            }
        }
        return visits;
    }

    // ✅ Create visit
    @PostMapping
    public Visit createVisit(@RequestBody Visit visit) {
        visit.setStatus(VisitStatus.PENDING_APPROVAL);
        visit.setRequestedAt(LocalDateTime.now());
        Visit saved = visitRepository.save(visit);
        if (saved.getVisitor() != null && saved.getVisitor().getPhotoPath() != null) {
            saved.getVisitor().setPhotoPath(buildFileUrl(saved.getVisitor().getPhotoPath()));
        }
        return saved;
    }

    // ✅ Approve visit
    @PostMapping("/{id}/approve")
    public ResponseEntity<Visit> approveVisit(@PathVariable Long id) {
        Visit visit = visitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Visit not found"));
        visit.setStatus(VisitStatus.APPROVED);
        visit.setApprovedAt(LocalDateTime.now());
        Visit saved = visitRepository.save(visit);
        if (saved.getVisitor() != null && saved.getVisitor().getPhotoPath() != null) {
            saved.getVisitor().setPhotoPath(buildFileUrl(saved.getVisitor().getPhotoPath()));
        }
        return ResponseEntity.ok(saved);
    }

    // ✅ Check-in
    @PostMapping("/{id}/checkin")
    public ResponseEntity<Visit> checkInVisit(@PathVariable Long id) {
        Visit visit = visitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Visit not found"));
        visit.setStatus(VisitStatus.CHECKED_IN);
        visit.setCheckInAt(LocalDateTime.now());
        Visit saved = visitRepository.save(visit);
        if (saved.getVisitor() != null && saved.getVisitor().getPhotoPath() != null) {
            saved.getVisitor().setPhotoPath(buildFileUrl(saved.getVisitor().getPhotoPath()));
        }
        return ResponseEntity.ok(saved);
    }

    // ✅ Check-out
    @PostMapping("/{id}/checkout")
    public ResponseEntity<Visit> checkOutVisit(@PathVariable Long id) {
        Visit visit = visitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Visit not found"));
        visit.setStatus(VisitStatus.CHECKED_OUT);
        visit.setCheckOutAt(LocalDateTime.now());
        Visit saved = visitRepository.save(visit);
        if (saved.getVisitor() != null && saved.getVisitor().getPhotoPath() != null) {
            saved.getVisitor().setPhotoPath(buildFileUrl(saved.getVisitor().getPhotoPath()));
        }
        return ResponseEntity.ok(saved);
    }

    // ✅ Visitor Pass PDF with photo
    @GetMapping("/{id}/pass")
    public ResponseEntity<byte[]> generateVisitorPass(@PathVariable Long id) {
        Visit visit = visitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Visit not found"));

        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();

            // Photo top-right
            if (visit.getVisitor() != null && visit.getVisitor().getPhotoPath() != null) {
                String photoPath = System.getProperty("user.dir") + visit.getVisitor().getPhotoPath();
                try {
                    Image img = Image.getInstance(photoPath);
                    img.scaleToFit(100, 100);
                    img.setAbsolutePosition(450, 750);
                    document.add(img);
                } catch (Exception e) {
                    System.out.println("Photo not found for PDF: " + e.getMessage());
                }
            }

            document.add(new Paragraph("Visitor Pass", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16)));
            document.add(new Paragraph("-------------------------"));
            document.add(new Paragraph("Visitor Name: " + visit.getVisitor().getName()));
            document.add(new Paragraph("Email: " + visit.getVisitor().getEmail()));
            document.add(new Paragraph("Phone: " + visit.getVisitor().getPhone()));
            document.add(new Paragraph("Company: " + visit.getVisitingCompany().getName()));
            document.add(new Paragraph("Type: " + visit.getType()));
            document.add(new Paragraph("Pass Code: " + visit.getPassCode()));
            document.add(new Paragraph("Status: " + visit.getStatus()));
            document.add(new Paragraph("Check-In: " + visit.getCheckInAt()));
            document.add(new Paragraph("Check-Out: " + visit.getCheckOutAt()));

            document.close();

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=visitor-pass-" + id + ".pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(out.toByteArray());

        } catch (DocumentException e) {
            throw new RuntimeException("Error generating PDF", e);
        }
    }

    // ✅ Report as JSON
    @GetMapping("/report")
    public List<Visit> report(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) VisitorType type
    ) {
        if (from == null) from = LocalDateTime.now().minusMonths(1);
        if (to == null) to = LocalDateTime.now();

        if (companyId != null && type != null) {
            return visitRepository.findByRequestedAtBetweenAndVisitingCompany_IdAndType(from, to, companyId, type);
        } else if (companyId != null) {
            return visitRepository.findByRequestedAtBetweenAndVisitingCompany_Id(from, to, companyId);
        } else if (type != null) {
            return visitRepository.findByRequestedAtBetweenAndType(from, to, type);
        } else {
            return visitRepository.findByRequestedAtBetween(from, to);
        }
    }

    // ✅ Report as PDF
    @GetMapping("/report/pdf")
    public ResponseEntity<byte[]> reportPdf(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) VisitorType type
    ) {
        List<Visit> visits = report(from, to, companyId, type);

        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();

            document.add(new Paragraph("Visitor Report", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16)));
            document.add(new Paragraph("Period: " + (from != null ? from : "N/A") + " to " + (to != null ? to : "N/A")));
            document.add(new Paragraph("Company: " + (companyId != null ? companyId : "All")));
            document.add(new Paragraph("Type: " + (type != null ? type : "All")));
            document.add(new Paragraph("Total Visits: " + visits.size()));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.addCell("Visitor");
            table.addCell("Company");
            table.addCell("Type");
            table.addCell("Status");
            table.addCell("Check-In");
            table.addCell("Check-Out");

            for (Visit v : visits) {
                table.addCell(v.getVisitor().getName());
                table.addCell(v.getVisitingCompany().getName());
                table.addCell(v.getType().toString());
                table.addCell(v.getStatus().toString());
                table.addCell(v.getCheckInAt() != null ? v.getCheckInAt().toString() : "-");
                table.addCell(v.getCheckOutAt() != null ? v.getCheckOutAt().toString() : "-");
            }

            document.add(table);
            document.close();

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=visitor-report.pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(out.toByteArray());

        } catch (DocumentException e) {
            throw new RuntimeException("Error generating report PDF", e);
        }
    }
}
