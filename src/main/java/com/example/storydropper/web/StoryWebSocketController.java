package com.example.storydropper.web;

import com.example.storydropper.domain.Reply;
import com.example.storydropper.domain.Story;
import com.example.storydropper.service.StoryService;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
public class StoryWebSocketController {

    private final StoryService storyService;
    private final SimpMessagingTemplate messagingTemplate;

    public StoryWebSocketController(StoryService storyService, SimpMessagingTemplate messagingTemplate) {
        this.storyService = storyService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/story.create")
    public void createStory(@Payload String content) {
        try {
            Story story = storyService.createStory(content);
            messagingTemplate.convertAndSend("/topic/stories", story);
        } catch (IllegalArgumentException e) {
            // Ignore invalid
        }
    }

    @MessageMapping("/reply.create")
    public void createReply(@Payload Map<String, String> payload) {
        try {
            Long storyId = Long.parseLong(payload.get("storyId"));
            String content = payload.get("content");
            Reply reply = storyService.createReply(storyId, content);
            messagingTemplate.convertAndSend("/topic/replies/" + storyId, reply);
        } catch (Exception e) {
            // Ignore invalid
        }
    }

    @MessageMapping("/react")
    public void reactToStory(@Payload Long storyId) {
        try {
            Story updatedStory = storyService.incrementReaction(storyId);
            messagingTemplate.convertAndSend("/topic/reactions", updatedStory);
        } catch (Exception e) {
            // Ignore invalid
        }
    }
}
