package com.groupstory.controller;

import com.groupstory.dto.StoryDTO;
import com.groupstory.model.Comment;
import com.groupstory.model.Story;
import com.groupstory.model.StoryLine;
import com.groupstory.model.User;
import com.groupstory.service.CommentService;
import com.groupstory.service.StoryService;
import com.groupstory.service.VoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class StoryController {
    
    private final StoryService storyService;
    private final CommentService commentService;
    private final VoteService voteService;
    
    @GetMapping("/")
    public String home(@RequestParam(defaultValue = "active") String feed,
                      @RequestParam(defaultValue = "0") int page,
                      Model model) {
        PageRequest pageRequest = PageRequest.of(page, 20);
        Page<Story> stories = storyService.getStoriesByFeed(feed, pageRequest);
        
        model.addAttribute("stories", stories);
        model.addAttribute("currentFeed", feed);
        return "index";
    }
    
    @GetMapping("/stories/{id}")
    public String viewStory(@PathVariable UUID id,
                           @AuthenticationPrincipal User currentUser,
                           Model model) {
        Story story = storyService.getStoryById(id);
        List<StoryLine> storyLines = storyService.getStoryLines(id);
        List<Comment> comments = commentService.getCommentsForStory(story);
        
        String fullText = storyService.getFullStoryText(id);
        
        boolean isAuthor = currentUser != null && 
            story.getAuthor().getId().equals(currentUser.getId());
        
        Set<UUID> userVotes = Set.of();
        if (currentUser != null) {
            userVotes = voteService.getUserVotesForStory(story, currentUser);
        }
        
        model.addAttribute("story", story);
        model.addAttribute("storyLines", storyLines);
        model.addAttribute("fullText", fullText);
        model.addAttribute("comments", comments);
        model.addAttribute("isAuthor", isAuthor);
        model.addAttribute("userVotes", userVotes);
        
        return "story-view";
    }
    
    @GetMapping("/stories/create")
    public String showCreateForm(Model model) {
        model.addAttribute("storyDTO", new StoryDTO());
        return "create-story";
    }
    
    @PostMapping("/stories/create")
    public String createStory(@Valid @ModelAttribute StoryDTO storyDTO,
                             BindingResult result,
                             @AuthenticationPrincipal User currentUser,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "create-story";
        }
        
        Story story = storyService.createStory(storyDTO, currentUser);
        redirectAttributes.addFlashAttribute("message", "Story created successfully!");
        
        return "redirect:/stories/" + story.getId();
    }
    
    @PostMapping("/stories/{id}/close-round")
    public String closeRound(@PathVariable UUID id,
                            @AuthenticationPrincipal User currentUser,
                            RedirectAttributes redirectAttributes) {
        try {
            storyService.closeRound(id, currentUser);
            redirectAttributes.addFlashAttribute("success", "Round closed successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/stories/" + id;
    }
}
