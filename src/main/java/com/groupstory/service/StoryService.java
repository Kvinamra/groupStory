package com.groupstory.service;

import com.groupstory.dto.StoryDTO;
import com.groupstory.model.*;
import com.groupstory.repository.StoryLineRepository;
import com.groupstory.repository.StoryRepository;
import com.groupstory.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StoryService {
    
    private final StoryRepository storyRepository;
    private final StoryLineRepository storyLineRepository;
    private final CommentRepository commentRepository;
    
    @Transactional
    @CacheEvict(value = "feed", allEntries = true)
    public Story createStory(StoryDTO dto, User author) {
        LocalDateTime closesAt = dto.getNextRoundClosesAt();
        if (closesAt == null && dto.getDurationMinutes() != null) {
            closesAt = LocalDateTime.now().plusMinutes(dto.getDurationMinutes());
        }
        
        Story story = Story.builder()
            .author(author)
            .title(dto.getTitle())
            .openingLine(dto.getOpeningLine())
            .status(StoryStatus.ACTIVE)
            .nextRoundClosesAt(closesAt)
            .build();
        
        story = storyRepository.save(story);
        
        // Create initial story line
        StoryLine firstLine = StoryLine.builder()
            .story(story)
            .content(dto.getOpeningLine())
            .author(author)
            .position(1)
            .branchName("main")
            .build();
        
        storyLineRepository.save(firstLine);
        
        return story;
    }
    
    @Transactional
    @Cacheable(value = "stories", key = "#id")
    public Story getStoryById(UUID id) {
        Story story = storyRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Story not found"));
        story.incrementViewCount();
        storyRepository.save(story);
        return story;
    }
    
    @Cacheable(value = "feed", key = "#feedType + '_' + #pageable.pageNumber")
    public Page<Story> getStoriesByFeed(String feedType, Pageable pageable) {
        return switch (feedType.toLowerCase()) {
            case "active" -> storyRepository.findByStatusOrderByNextRoundClosesAtAsc(
                StoryStatus.ACTIVE, pageable);
            case "popular" -> storyRepository.findByStatusOrderByViewCountDesc(
                StoryStatus.ACTIVE, pageable);
            case "completed" -> storyRepository.findByStatusOrderByClosedAtDesc(
                StoryStatus.CLOSED, pageable);
            default -> storyRepository.findAllByOrderByCreatedAtDesc(pageable);
        };
    }
    
    @Transactional
    @CacheEvict(value = {"stories", "feed"}, allEntries = true)
    public void closeRound(UUID storyId, User user) {
        Story story = getStoryById(storyId);
        
        if (!story.getAuthor().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Only the author can close the round");
        }
        
        if (story.getStatus() != StoryStatus.ACTIVE) {
            throw new IllegalArgumentException("Story is not active");
        }
        
        // Find winner (highest vote count, earliest if tie)
        Comment winner = commentRepository
            .findTopByStoryAndIsDeletedFalseOrderByVoteCountDescCreatedAtAsc(story)
            .orElseThrow(() -> new IllegalArgumentException("No comments to select winner from"));
        
        // Create new story line
        int nextPosition = storyLineRepository.findByStoryOrderByPositionAsc(story).size() + 1;
        
        StoryLine newLine = StoryLine.builder()
            .story(story)
            .content(winner.getContent())
            .author(winner.getAuthor())
            .position(nextPosition)
            .branchName("main")
            .build();
        
        storyLineRepository.save(newLine);
        
        // Mark comment as winner
        winner.setIsWinner(true);
        commentRepository.save(winner);
    }
    
    public String getFullStoryText(UUID storyId) {
        Story story = storyRepository.findById(storyId)
            .orElseThrow(() -> new IllegalArgumentException("Story not found"));
        
        List<StoryLine> lines = storyLineRepository.findByStoryAndBranchNameOrderByPositionAsc(
            story, "main");
        
        return lines.stream()
            .map(StoryLine::getContent)
            .collect(Collectors.joining(" "));
    }
    
    public List<StoryLine> getStoryLines(UUID storyId) {
        Story story = storyRepository.findById(storyId)
            .orElseThrow(() -> new IllegalArgumentException("Story not found"));
        return storyLineRepository.findByStoryOrderByPositionAsc(story);
    }
}
