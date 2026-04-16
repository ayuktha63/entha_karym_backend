package com.example.storydropper.web;

import com.example.storydropper.domain.Reply;
import com.example.storydropper.domain.Story;
import com.example.storydropper.repository.ReplyRepository;
import com.example.storydropper.repository.StoryRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class StoryRestController {

    private final StoryRepository storyRepository;
    private final ReplyRepository replyRepository;

    public StoryRestController(StoryRepository storyRepository, ReplyRepository replyRepository) {
        this.storyRepository = storyRepository;
        this.replyRepository = replyRepository;
    }

    @GetMapping("/stories")
    public List<Story> getAllStories() {
        return storyRepository.findAllByOrderByCreatedAtDesc();
    }

    @GetMapping("/replies/{storyId}")
    public List<Reply> getRepliesByStoryId(@PathVariable Long storyId) {
        return replyRepository.findByStoryIdOrderByCreatedAtAsc(storyId);
    }
}
