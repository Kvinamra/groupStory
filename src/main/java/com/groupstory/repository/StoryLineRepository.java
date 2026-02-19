package com.groupstory.repository;

import com.groupstory.model.Story;
import com.groupstory.model.StoryLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface StoryLineRepository extends JpaRepository<StoryLine, UUID> {
    
    List<StoryLine> findByStoryOrderByPositionAsc(Story story);
    
    List<StoryLine> findByStoryAndBranchNameOrderByPositionAsc(Story story, String branchName);
    
    long countByStory(Story story);
}
