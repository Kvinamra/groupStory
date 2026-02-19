package com.groupstory.repository;

import com.groupstory.model.Comment;
import com.groupstory.model.Story;
import com.groupstory.model.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CommentRepository extends JpaRepository<Comment, UUID> {
    
    // Get active comments for a story sorted by vote count (highest first)
    List<Comment> findByStoryAndIsDeletedFalseOrderByVoteCountDescCreatedAtAsc(Story story);
    
    // Find top comment by vote count (for winner selection)
    Optional<Comment> findTopByStoryAndIsDeletedFalseOrderByVoteCountDescCreatedAtAsc(Story story);
    
    // Count comments by author
    long countByAuthor(User author);
    
    // Count winning comments by author
    long countByAuthorAndIsWinnerTrue(User author);
    
    // Get user's recent comments
    List<Comment> findByAuthorOrderByCreatedAtDesc(User author, Pageable pageable);
    
    // Count active comments for a story
    long countByStoryAndIsDeletedFalse(Story story);
}
