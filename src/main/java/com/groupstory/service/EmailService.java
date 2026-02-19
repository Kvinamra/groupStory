package com.groupstory.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    
    private final JavaMailSender mailSender;
    
    public void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            message.setFrom("noreply@groupstory.com");
            
            mailSender.send(message);
            log.info("Email sent successfully to {}", to);
        } catch (Exception e) {
            // Log error but don't throw - email sending is non-critical
            log.warn("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
    
    public void sendRoundClosingReminderEmail(String email, String storyTitle, String timeRemaining) {
        String subject = "Story Round Closing Soon - " + storyTitle;
        String body = String.format(
            "Hello!\n\n" +
            "Your story '%s' round will close in %s.\n\n" +
            "Don't forget to check the submissions and close the round when you're ready!\n\n" +
            "Visit GroupStory to manage your story.\n\n" +
            "Best regards,\n" +
            "The GroupStory Team",
            storyTitle, timeRemaining
        );
        
        sendEmail(email, subject, body);
    }
}
