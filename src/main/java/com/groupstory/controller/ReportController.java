package com.groupstory.controller;

import com.groupstory.dto.ReportDTO;
import com.groupstory.model.Report;
import com.groupstory.model.ReportStatus;
import com.groupstory.model.User;
import com.groupstory.service.CommentService;
import com.groupstory.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class ReportController {
    
    private final ReportService reportService;
    private final CommentService commentService;
    
    @PostMapping("/reports")
    @ResponseBody
    public ResponseEntity<?> createReport(@Valid @RequestBody ReportDTO reportDTO,
                                         @AuthenticationPrincipal User currentUser) {
        if (currentUser == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Please login to report content");
            return ResponseEntity.status(401).body(error);
        }
        
        try {
            Report report = reportService.createReport(reportDTO, currentUser);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Report submitted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/admin/reports")
    @PreAuthorize("hasRole('ADMIN')")
    public String viewReports(@RequestParam(defaultValue = "0") int page,
                             Model model) {
        PageRequest pageRequest = PageRequest.of(page, 20);
        Page<Report> reports = reportService.getPendingReports(pageRequest);
        
        model.addAttribute("reports", reports);
        return "admin-reports";
    }
    
    @PostMapping("/admin/reports/{id}/dismiss")
    @PreAuthorize("hasRole('ADMIN')")
    public String dismissReport(@PathVariable UUID id,
                               @AuthenticationPrincipal User admin) {
        reportService.updateReportStatus(id, ReportStatus.DISMISSED, admin);
        return "redirect:/admin/reports";
    }
    
    @PostMapping("/admin/reports/{id}/remove-content")
    @PreAuthorize("hasRole('ADMIN')")
    public String removeContent(@PathVariable UUID id,
                               @AuthenticationPrincipal User admin) {
        Report report = reportService.getPendingReports(PageRequest.of(0, 1000))
            .stream()
            .filter(r -> r.getId().equals(id))
            .findFirst()
            .orElseThrow();
        
        // Soft delete the content
        commentService.deleteComment(report.getContentId(), admin);
        
        reportService.updateReportStatus(id, ReportStatus.REVIEWED, admin);
        return "redirect:/admin/reports";
    }
}
