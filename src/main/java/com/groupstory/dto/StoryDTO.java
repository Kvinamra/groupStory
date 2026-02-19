package com.groupstory.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class StoryDTO {
    
    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters")
    private String title;
    
    @NotBlank(message = "Opening line is required")
    @Size(min = 10, max = 280, message = "Opening line must be between 10 and 280 characters")
    private String openingLine;
    
    @Future(message = "Time window must be in the future")
    private LocalDateTime nextRoundClosesAt;
    
    // Alternative: duration in minutes
    private Integer durationMinutes;
}
