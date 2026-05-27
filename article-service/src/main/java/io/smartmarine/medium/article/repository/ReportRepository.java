package io.smartmarine.medium.article.repository;

import io.smartmarine.medium.article.domain.Report;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ReportRepository extends JpaRepository<Report, UUID> {
    Page<Report> findByStatus(Report.Status status, Pageable pageable);
}
