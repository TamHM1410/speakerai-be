package com.speakerAi.theory.controller;

import com.speakerAi.theory.dto.response.TheoryContentResponse;
import com.speakerAi.theory.dto.response.TheoryTopicResponse;
import com.speakerAi.theory.service.TheoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/theory")
public class TheoryController {

    private final TheoryService theoryService;

    public TheoryController(TheoryService theoryService) {
        this.theoryService = theoryService;
    }

    @GetMapping("/topics")
    public ResponseEntity<List<TheoryTopicResponse>> getAllTopics() {
        return ResponseEntity.ok(theoryService.getAllTopics());
    }

    @GetMapping("/{id}")
    public ResponseEntity<List<TheoryContentResponse>> getContentsByTopic(@PathVariable UUID id) {
        return ResponseEntity.ok(theoryService.getContentsByTopic(id));
    }
}
