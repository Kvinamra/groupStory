package com.groupstory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CommentDTO {
    
    @NotBlank(message = "Comment content is required")
    @Size(min = 10, max = 280, message = "Comment must be between 10 and 280 characters")
    private String content;
}
