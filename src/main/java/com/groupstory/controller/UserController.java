package com.groupstory.controller;

import com.groupstory.model.Story;
import com.groupstory.model.User;
import com.groupstory.repository.CommentRepository;
import com.groupstory.repository.StoryRepository;
import com.groupstory.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    private final StoryRepository storyRepository;
    private final CommentRepository commentRepository;
    
    @GetMapping("/users/{username}")
    public String viewProfile(@PathVariable String username, Model model) {
        User user = userService.getUserByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        long storyCount = storyRepository.countByAuthor(user);
        long winningContributions = commentRepository.countByAuthorAndIsWinnerTrue(user);
        long totalContributions = commentRepository.countByAuthor(user);
        
        List<Story> userStories = storyRepository
            .findByAuthorOrderByCreatedAtDesc(user, PageRequest.of(0, 10))
            .getContent();
        
        model.addAttribute("profileUser", user);
        model.addAttribute("storyCount", storyCount);
        model.addAttribute("winningContributions", winningContributions);
        model.addAttribute("totalContributions", totalContributions);
        model.addAttribute("userStories", userStories);
        
        return "profile";
    }
}
