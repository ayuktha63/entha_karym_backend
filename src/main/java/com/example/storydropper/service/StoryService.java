package com.example.storydropper.service;

import com.example.storydropper.domain.Reply;
import com.example.storydropper.domain.Story;
import com.example.storydropper.repository.ReplyRepository;
import com.example.storydropper.repository.StoryRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class StoryService {

    private final StoryRepository storyRepository;
    private final ReplyRepository replyRepository;

    public StoryService(StoryRepository storyRepository, ReplyRepository replyRepository) {
        this.storyRepository = storyRepository;
        this.replyRepository = replyRepository;
    }

    @Transactional
    public Story createStory(String content) {
        if (content == null || content.trim().isEmpty() || containsLinks(content)) {
            throw new IllegalArgumentException("Invalid content");
        }
        Story story = new Story();
        story.setContent(filterAbusiveWords(content.trim()));
        return storyRepository.save(story);
    }

    @Transactional
    public Reply createReply(Long storyId, String content) {
        if (content == null || content.trim().isEmpty() || containsLinks(content)) {
            throw new IllegalArgumentException("Invalid content");
        }
        Story story = storyRepository.findById(storyId).orElseThrow(() -> new IllegalArgumentException("Story not found"));
        Reply reply = new Reply();
        reply.setContent(filterAbusiveWords(content.trim()));
        reply.setStory(story);
        return replyRepository.save(reply);
    }

    @Transactional
    public Story incrementReaction(Long storyId) {
        Story story = storyRepository.findById(storyId).orElseThrow(() -> new IllegalArgumentException("Story not found"));
        story.setReactions(story.getReactions() + 1);
        return storyRepository.save(story);
    }

    private boolean containsLinks(String text) {
        return text.contains("http://") || text.contains("https://") || text.contains("www.");
    }

    private String filterAbusiveWords(String text) {
        // Very simple filter check
        String[] bWords = {"badword1", "badword2"};
        String filteredText = text;
        for (String w : bWords) {
            filteredText = filteredText.replaceAll("(?i)" + w, "***");
        }
        return filteredText;
    }

    @Scheduled(cron = "0 0 0 * * *") // Run daily at midnight
    @Transactional
    public void deleteStaleStories() {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        // Story cascade deletes replies
        storyRepository.findAll().stream()
            .filter(story -> story.getCreatedAt().isBefore(thirtyDaysAgo))
            .forEach(storyRepository::delete);
    }
}
