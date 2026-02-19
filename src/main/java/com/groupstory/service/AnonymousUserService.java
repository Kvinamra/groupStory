package com.groupstory.service;

import com.groupstory.model.User;
import com.groupstory.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Random;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AnonymousUserService {
    
    private final UserRepository userRepository;
    private static final String ANONYMOUS_USER_SESSION_KEY = "ANONYMOUS_USER_ID";
    
    @Transactional
    public User getOrCreateAnonymousUser(HttpServletRequest request) {
        HttpSession session = request.getSession();
        String userId = (String) session.getAttribute(ANONYMOUS_USER_SESSION_KEY);
        
        if (userId != null) {
            return userRepository.findById(java.util.UUID.fromString(userId))
                .orElseGet(() -> createNewAnonymousUser(session));
        }
        
        return createNewAnonymousUser(session);
    }
    
    private User createNewAnonymousUser(HttpSession session) {
        String randomUsername = generateRandomUsername();
        
        User anonymousUser = User.builder()
            .username(randomUsername)
            .isAnonymous(true)
            .anonymousCommentCount(0)
            .roles(Set.of("ROLE_ANONYMOUS"))
            .build();
        
        anonymousUser = userRepository.save(anonymousUser);
        session.setAttribute(ANONYMOUS_USER_SESSION_KEY, anonymousUser.getId().toString());
        
        return anonymousUser;
    }
    
    @Transactional
    public void incrementAnonymousCommentCount(User user) {
        user.setAnonymousCommentCount(user.getAnonymousCommentCount() + 1);
        userRepository.save(user);
    }
    
    private String generateRandomUsername() {
        String[] adjectives = {"Wandering", "Silent", "Curious", "Mystic", "Hidden", "Lost", "Brave", "Swift"};
        String[] nouns = {"Traveler", "Writer", "Dreamer", "Seeker", "Observer", "Wanderer", "Storyteller"};
        
        Random random = new Random();
        String adjective = adjectives[random.nextInt(adjectives.length)];
        String noun = nouns[random.nextInt(nouns.length)];
        int number = random.nextInt(9999);
        
        return String.format("%s%s_%d", adjective, noun, number);
    }
}
