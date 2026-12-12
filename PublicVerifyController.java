package com.certverify.controller;

import com.certverify.service.CertificateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/verify")
public class PublicVerifyController {

    private final CertificateService certService;

    public PublicVerifyController(CertificateService certService) {
        this.certService = certService;
    }

    @GetMapping("/{code}")
    public ResponseEntity<Map<String, Object>> verifyByCode(@PathVariable String code) {
        return ResponseEntity.ok(certService.verifyCertificate(code));
    }
}
