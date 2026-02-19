package com.groupstory.repository;

import com.groupstory.model.Report;
import com.groupstory.model.ReportStatus;
import com.groupstory.model.User;
import com.groupstory.model.ContentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ReportRepository extends JpaRepository<Report, UUID> {
    
    Page<Report> findByStatusOrderByCreatedAtDesc(ReportStatus status, Pageable pageable);
    
    boolean existsByReporterAndContentTypeAndContentId(User reporter, ContentType contentType, UUID contentId);
}
