package com.certverify.repository;

import com.certverify.model.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    List<Certificate> findByStudentIdOrderByRequestedAtDesc(Long studentId);
    List<Certificate> findAllByOrderByRequestedAtDesc();
    Optional<Certificate> findByCertificateCode(String certificateCode);
    long countByStatus(Certificate.Status status);
}
