package com.groupstory.controller;

import com.groupstory.model.User;
import com.groupstory.service.VoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class VoteController {
    
    private final VoteService voteService;
    
    @PostMapping("/comments/{commentId}/vote")
    @ResponseBody
    public ResponseEntity<?> upvote(@PathVariable UUID commentId,
                                   @AuthenticationPrincipal User currentUser) {
        if (currentUser == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Please login to vote");
            return ResponseEntity.status(401).body(error);
        }
        
        try {
            Map<String, Object> result = voteService.upvote(commentId, currentUser);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
