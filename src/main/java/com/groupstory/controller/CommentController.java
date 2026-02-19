package com.groupstory.controller;

import com.groupstory.dto.CommentDTO;
import com.groupstory.model.Comment;
import com.groupstory.model.Story;
import com.groupstory.model.User;
import com.groupstory.service.AnonymousUserService;
import com.groupstory.service.CommentService;
import com.groupstory.service.StoryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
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
public class CommentController {
    
    private final CommentService commentService;
    private final StoryService storyService;
    private final AnonymousUserService anonymousUserService;
    
    @PostMapping("/stories/{storyId}/comments")
    @ResponseBody
    public ResponseEntity<?> submitComment(@PathVariable UUID storyId,
                                          @Valid @RequestBody CommentDTO commentDTO,
                                          @AuthenticationPrincipal User currentUser,
                                          HttpServletRequest request) {
        try {
            Story story = storyService.getStoryById(storyId);
            
            User author = currentUser;
            if (author == null) {
                author = anonymousUserService.getOrCreateAnonymousUser(request);
                anonymousUserService.incrementAnonymousCommentCount(author);
            }
            
            Comment comment = commentService.submitComment(commentDTO, story, author);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("comment", comment);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping("/comments/{id}/delete")
    public String deleteComment(@PathVariable UUID id,
                               @AuthenticationPrincipal User currentUser) {
        Comment comment = commentService.getCommentById(id);
        commentService.deleteComment(id, currentUser);
        return "redirect:/stories/" + comment.getStory().getId();
    }
}
