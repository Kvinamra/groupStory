package com.groupstory.config;

import com.groupstory.model.Story;
import com.groupstory.model.StoryStatus;
import com.groupstory.repository.StoryRepository;
import com.groupstory.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ScheduledTasks {
    
    private final StoryRepository storyRepository;
    private final EmailService emailService;
    
    /**
     * Check for stories with expired time windows every 5 minutes
     */
    @Scheduled(fixedDelay = 300000) // 5 minutes
    public void checkExpiredStories() {
        log.info("Checking for expired story rounds...");
        
        List<Story> expiredStories = storyRepository
            .findByStatusAndNextRoundClosesAtBefore(StoryStatus.ACTIVE, LocalDateTime.now());
        
        for (Story story : expiredStories) {
            log.info("Story {} has expired round at {}", story.getId(), story.getNextRoundClosesAt());
            
            // Send notification to author
            if (story.getAuthor().getEmail() != null && !story.getAuthor().getIsAnonymous()) {
                emailService.sendEmail(
                    story.getAuthor().getEmail(),
                    "Story Round Has Closed - " + story.getTitle(),
                    String.format(
                        "Hello %s,\n\n" +
                        "The time window for your story '%s' has expired.\n\n" +
                        "Please visit the story page to select the winning continuation and continue your story.\n\n" +
                        "Visit: http://localhost:8080/stories/%s\n\n" +
                        "Best regards,\n" +
                        "The GroupStory Team",
                        story.getAuthor().getUsername(),
                        story.getTitle(),
                        story.getId()
                    )
                );
            }
            
            // Optional: Auto-close the round (currently just notifying)
            // storyService.closeRound(story.getId(), story.getAuthor());
        }
        
        log.info("Processed {} expired stories", expiredStories.size());
    }
    
    /**
     * Send reminder emails 1 hour before round closes
     */
    @Scheduled(fixedDelay = 300000) // Check every 5 minutes
    public void sendRoundClosingReminders() {
        LocalDateTime oneHourFromNow = LocalDateTime.now().plusHours(1);
        LocalDateTime fiveMinutesEarlier = oneHourFromNow.minusMinutes(5);
        
        List<Story> soonClosingStories = storyRepository
            .findByStatusAndNextRoundClosesAtBefore(StoryStatus.ACTIVE, oneHourFromNow);
        
        for (Story story : soonClosingStories) {
            // Only send if within the 5-minute window to avoid duplicate emails
            if (story.getNextRoundClosesAt().isAfter(fiveMinutesEarlier)) {
                if (story.getAuthor().getEmail() != null && !story.getAuthor().getIsAnonymous()) {
                    Duration remaining = Duration.between(LocalDateTime.now(), story.getNextRoundClosesAt());
                    long minutes = remaining.toMinutes();
                    
                    emailService.sendRoundClosingReminderEmail(
                        story.getAuthor().getEmail(),
                        story.getTitle(),
                        minutes + " minutes"
                    );
                    
                    log.info("Sent closing reminder for story {} to {}", 
                        story.getId(), story.getAuthor().getEmail());
                }
            }
        }
    }
}
