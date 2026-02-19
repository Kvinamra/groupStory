package com.groupstory.service;

import com.groupstory.dto.ReportDTO;
import com.groupstory.model.Report;
import com.groupstory.model.ReportStatus;
import com.groupstory.model.User;
import com.groupstory.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReportService {
    
    private final ReportRepository reportRepository;
    
    @Transactional
    public Report createReport(ReportDTO dto, User reporter) {
        // Check for duplicate report
        if (reportRepository.existsByReporterAndContentTypeAndContentId(
                reporter, dto.getContentType(), dto.getContentId())) {
            throw new IllegalArgumentException("You have already reported this content");
        }
        
        Report report = Report.builder()
            .contentType(dto.getContentType())
            .contentId(dto.getContentId())
            .reporter(reporter)
            .reason(dto.getReason())
            .status(ReportStatus.PENDING)
            .build();
        
        return reportRepository.save(report);
    }
    
    public Page<Report> getPendingReports(Pageable pageable) {
        return reportRepository.findByStatusOrderByCreatedAtDesc(ReportStatus.PENDING, pageable);
    }
    
    @Transactional
    public void updateReportStatus(UUID reportId, ReportStatus status, User admin) {
        if (!admin.getRoles().contains("ROLE_ADMIN")) {
            throw new IllegalArgumentException("Only admins can update report status");
        }
        
        Report report = reportRepository.findById(reportId)
            .orElseThrow(() -> new IllegalArgumentException("Report not found"));
        
        report.setStatus(status);
        report.setReviewedAt(LocalDateTime.now());
        reportRepository.save(report);
    }
}
