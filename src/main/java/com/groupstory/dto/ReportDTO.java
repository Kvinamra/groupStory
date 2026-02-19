package com.groupstory.dto;

import com.groupstory.model.ContentType;
import com.groupstory.model.ReportReason;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class ReportDTO {
    
    @NotNull(message = "Content type is required")
    private ContentType contentType;
    
    @NotNull(message = "Content ID is required")
    private UUID contentId;
    
    @NotNull(message = "Reason is required")
    private ReportReason reason;
}
