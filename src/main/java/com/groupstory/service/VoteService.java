package com.groupstory.service;

import com.groupstory.model.Comment;
import com.groupstory.model.Story;
import com.groupstory.model.User;
import com.groupstory.model.Vote;
import com.groupstory.repository.CommentRepository;
import com.groupstory.repository.VoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VoteService {
    
    private final VoteRepository voteRepository;
    private final CommentRepository commentRepository;
    private final SimpMessagingTemplate messagingTemplate;
    
    @Transactional
    public Map<String, Object> upvote(UUID commentId, User user) {
        Comment comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new IllegalArgumentException("Comment not found"));
        
        // Check if user already voted
        if (voteRepository.existsByCommentAndUser(comment, user)) {
            throw new IllegalArgumentException("You have already voted on this comment");
        }
        
        // Create vote
        Vote vote = Vote.builder()
            .comment(comment)
            .user(user)
            .story(comment.getStory())
            .build();
        
        voteRepository.save(vote);
        
        // Increment vote count
        comment.incrementVoteCount();
        commentRepository.save(comment);
        
        // Send WebSocket update
        Map<String, Object> update = new HashMap<>();
        update.put("commentId", commentId);
        update.put("newVoteCount", comment.getVoteCount());
        
        messagingTemplate.convertAndSend(
            "/topic/story/" + comment.getStory().getId() + "/votes",
            update
        );
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("newVoteCount", comment.getVoteCount());
        return result;
    }
    
    public boolean hasUserVoted(Comment comment, User user) {
        return voteRepository.existsByCommentAndUser(comment, user);
    }
    
    public Set<UUID> getUserVotesForStory(Story story, User user) {
        return voteRepository.findCommentIdsByStoryAndUser(story, user);
    }
}
