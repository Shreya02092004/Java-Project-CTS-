package com.certverify.controller;

import com.certverify.model.Certificate;
import com.certverify.repository.CertificateRepository;
import com.certverify.service.CertificateService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final CertificateRepository certRepo;
    private final CertificateService certService;

    public AdminController(CertificateRepository certRepo, CertificateService certService) {
        this.certRepo = certRepo;
        this.certService = certService;
    }

    private boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("role"));
    }

    @GetMapping("/certificates")
    public ResponseEntity<?> getDashboardData(HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("error", "Admin access required."));
        }

        return ResponseEntity.ok(Map.of(
                "certificates", certRepo.findAllByOrderByRequestedAtDesc(),
                "stats", Map.of(
                        "total", certRepo.count(),
                        "pending", certRepo.countByStatus(Certificate.Status.PENDING),
                        "approved", certRepo.countByStatus(Certificate.Status.APPROVED),
                        "rejected", certRepo.countByStatus(Certificate.Status.REJECTED)
                )
        ));
    }

    @PutMapping("/verify/{id}")
    public ResponseEntity<?> verifyCertificate(@PathVariable Long id,
                                               @RequestBody Map<String, String> body,
                                               HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("error", "Admin access required."));
        }

        Long adminId = (Long) session.getAttribute("userId");
        Certificate updated = certService.updateStatus(id, adminId, body.get("action"), body.get("remarks"));
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/report")
    public ResponseEntity<String> downloadCsvReport(HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(403).build();
        }

        String csvContent = certService.generateCsvReport();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=certificate_report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvContent);
    }
}
