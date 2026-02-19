package com.groupstory.repository;

import com.groupstory.model.Story;
import com.groupstory.model.StoryStatus;
import com.groupstory.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface StoryRepository extends JpaRepository<Story, UUID> {
    
    // Active stories sorted by closing time (closing soon first)
    Page<Story> findByStatusOrderByNextRoundClosesAtAsc(StoryStatus status, Pageable pageable);
    
    // Popular stories by view count
    Page<Story> findByStatusOrderByViewCountDesc(StoryStatus status, Pageable pageable);
    
    // All stories ordered by creation date (newest first)
    Page<Story> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    // Completed stories sorted by closed date
    Page<Story> findByStatusOrderByClosedAtDesc(StoryStatus status, Pageable pageable);
    
    // Find stories by author
    Page<Story> findByAuthorOrderByCreatedAtDesc(User author, Pageable pageable);
    
    // Find stories with expired time windows
    List<Story> findByStatusAndNextRoundClosesAtBefore(StoryStatus status, LocalDateTime dateTime);
    
    // Count stories by author
    long countByAuthor(User author);
    
    @Query("SELECT COUNT(c) FROM Comment c WHERE c.story.author = :author AND c.isWinner = true")
    long countWinningContributionsByAuthor(User author);
}
