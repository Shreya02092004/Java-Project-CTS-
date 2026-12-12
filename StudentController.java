package com.certverify.controller;

import com.certverify.model.Certificate;
import com.certverify.model.User;
import com.certverify.repository.CertificateRepository;
import com.certverify.repository.UserRepository;
import com.certverify.service.CertificateService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final UserRepository userRepo;
    private final CertificateRepository certRepo;
    private final CertificateService certService;

    public StudentController(UserRepository userRepo, CertificateRepository certRepo, CertificateService certService) {
        this.userRepo = userRepo;
        this.certRepo = certRepo;
        this.certService = certService;
    }

    @GetMapping("/certificates")
    public ResponseEntity<?> getMyCertificates(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Please sign in first."));
        }
        List<Certificate> list = certRepo.findByStudentIdOrderByRequestedAtDesc(userId);
        return ResponseEntity.ok(list);
    }

    @PostMapping("/request")
    public ResponseEntity<?> submitRequest(@RequestBody Map<String, String> body, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Please sign in first."));
        }

        String certType = body.get("certificateType");
        String courseName = body.get("courseName");
        if (certType == null || certType.isBlank() || courseName == null || courseName.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Certificate type and course name are required."));
        }

        User student = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("Student account not found."));

        Certificate created = certService.createRequest(student, certType, courseName);
        return ResponseEntity.ok(created);
    }
}
