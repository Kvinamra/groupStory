package com.groupstory.service;

import com.groupstory.dto.CommentDTO;
import com.groupstory.model.Comment;
import com.groupstory.model.Story;
import com.groupstory.model.User;
import com.groupstory.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommentService {
    
    private final CommentRepository commentRepository;
    private final SimpMessagingTemplate messagingTemplate;
    
    @Transactional
    public Comment submitComment(CommentDTO dto, Story story, User author) {
        Comment comment = Comment.builder()
            .story(story)
            .content(dto.getContent())
            .author(author)
            .voteCount(0L)
            .isWinner(false)
            .isDeleted(false)
            .build();
        
        comment = commentRepository.save(comment);
        
        // Send WebSocket notification
        messagingTemplate.convertAndSend(
            "/topic/story/" + story.getId() + "/comments",
            comment
        );
        
        return comment;
    }
    
    public List<Comment> getCommentsForStory(Story story) {
        return commentRepository.findByStoryAndIsDeletedFalseOrderByVoteCountDescCreatedAtAsc(story);
    }
    
    @Transactional
    public void deleteComment(UUID commentId, User user) {
        Comment comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new IllegalArgumentException("Comment not found"));
        
        // Check authorization (author or admin)
        if (!comment.getAuthor().getId().equals(user.getId()) && 
            !user.getRoles().contains("ROLE_ADMIN")) {
            throw new IllegalArgumentException("Not authorized to delete this comment");
        }
        
        comment.setIsDeleted(true);
        commentRepository.save(comment);
    }
    
    public Comment getCommentById(UUID id) {
        return commentRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Comment not found"));
    }
}
