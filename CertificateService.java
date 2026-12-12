package com.certverify.service;

import com.certverify.model.Certificate;
import com.certverify.model.User;
import com.certverify.repository.CertificateRepository;
import com.certverify.util.HashUtil;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class CertificateService {

    private final CertificateRepository certRepo;

    public CertificateService(CertificateRepository certRepo) {
        this.certRepo = certRepo;
    }

    public Certificate createRequest(User student, String certType, String courseName) {
        Certificate cert = new Certificate();
        cert.setStudent(student);
        cert.setCertificateType(certType.trim());
        cert.setCourseName(courseName.trim());
        cert.setStatus(Certificate.Status.PENDING);
        return certRepo.save(cert);
    }

    public Certificate updateStatus(Long certId, Long adminId, String action, String remarks) {
        Certificate cert = certRepo.findById(certId)
                .orElseThrow(() -> new RuntimeException("Certificate request not found."));

        cert.setVerifiedBy(adminId);
        cert.setRemarks(remarks != null ? remarks.trim() : "");

        if ("APPROVE".equalsIgnoreCase(action)) {
            cert.setStatus(Certificate.Status.APPROVED);
            cert.setIssueDate(LocalDate.now());
            cert.setCertificateCode(HashUtil.generateCertificateCode());
            cert.setDigitalHash(HashUtil.computeSha256(buildHashPayload(cert)));
        } else {
            cert.setStatus(Certificate.Status.REJECTED);
        }

        return certRepo.save(cert);
    }

    public Map<String, Object> verifyCertificate(String code) {
        Map<String, Object> result = new HashMap<>();
        if (code == null || code.isBlank()) {
            result.put("valid", false);
            result.put("message", "Please provide a valid Certificate ID.");
            return result;
        }

        Optional<Certificate> opt = certRepo.findByCertificateCode(code.trim().toUpperCase());
        if (opt.isEmpty() || opt.get().getStatus() != Certificate.Status.APPROVED) {
            result.put("valid", false);
            result.put("message", "Certificate not found or not yet approved.");
            return result;
        }

        Certificate cert = opt.get();
        String expectedHash = HashUtil.computeSha256(buildHashPayload(cert));
        boolean isAuthentic = expectedHash.equals(cert.getDigitalHash());

        result.put("valid", isAuthentic);
        result.put("message", isAuthentic ? "Authentic Digital Certificate" : "Integrity Warning: Record Tampered!");
        result.put("certificateCode", cert.getCertificateCode());
        result.put("studentName", cert.getStudent().getFullName());
        result.put("rollNumber", cert.getStudent().getRollNumber());
        result.put("department", cert.getStudent().getDepartment());
        result.put("certificateType", cert.getCertificateType());
        result.put("courseName", cert.getCourseName());
        result.put("issueDate", cert.getIssueDate());
        result.put("digitalHash", cert.getDigitalHash());
        return result;
    }

    public String generateCsvReport() {
        List<Certificate> all = certRepo.findAllByOrderByRequestedAtDesc();
        StringBuilder csv = new StringBuilder("Certificate Code,Student Name,Roll No,Department,Certificate Type,Course,Status,Issue Date,Remarks\n");

        for (Certificate c : all) {
            csv.append(csvEscape(c.getCertificateCode())).append(",")
               .append(csvEscape(c.getStudent().getFullName())).append(",")
               .append(csvEscape(c.getStudent().getRollNumber())).append(",")
               .append(csvEscape(c.getStudent().getDepartment())).append(",")
               .append(csvEscape(c.getCertificateType())).append(",")
               .append(csvEscape(c.getCourseName())).append(",")
               .append(c.getStatus().name()).append(",")
               .append(c.getIssueDate() != null ? c.getIssueDate().toString() : "Pending").append(",")
               .append(csvEscape(c.getRemarks()))
               .append("\n");
        }
        return csv.toString();
    }

    private String buildHashPayload(Certificate cert) {
        return cert.getCertificateCode() + "|"
                + cert.getStudent().getEmail() + "|"
                + cert.getCertificateType() + "|"
                + cert.getCourseName() + "|"
                + cert.getIssueDate();
    }

    private String csvEscape(String value) {
        if (value == null || value.isBlank()) {
            return "N/A";
        }
        String cleaned = value.replace("\"", "\"\"").replace("\n", " ").replace("\r", " ");
        return "\"" + cleaned + "\"";
    }
}
