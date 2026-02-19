package com.groupstory.repository;

import com.groupstory.model.Comment;
import com.groupstory.model.Story;
import com.groupstory.model.User;
import com.groupstory.model.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Repository
public interface VoteRepository extends JpaRepository<Vote, UUID> {
    
    boolean existsByCommentAndUser(Comment comment, User user);
    
    long countByComment(Comment comment);
    
    // Get all comment IDs that a user has voted on for a specific story
    @Query("SELECT v.comment.id FROM Vote v WHERE v.story = :story AND v.user = :user")
    Set<UUID> findCommentIdsByStoryAndUser(Story story, User user);
    
    // Get user's votes for a story
    List<Vote> findByStoryAndUser(Story story, User user);
}
