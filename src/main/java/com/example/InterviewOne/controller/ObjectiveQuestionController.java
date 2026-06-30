package com.example.InterviewOne.controller;

import com.example.InterviewOne.data.ObjectiveQuestionResponse;
import com.example.InterviewOne.data.SaveAttemptRequest;
import com.example.InterviewOne.service.ObjectiveQuestionService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/objective-questions")
@AllArgsConstructor
public class ObjectiveQuestionController {

    private final ObjectiveQuestionService objectiveQuestionService;

    @GetMapping("/{id}")
    public ObjectiveQuestionResponse findById(
            @PathVariable Long id,
            @RequestParam Long userId
    ) {
        return objectiveQuestionService.getById(id, userId);
    }

    @GetMapping
    public List<ObjectiveQuestionResponse> findAll(
            @RequestParam Long programId,
            @RequestParam Long topicId,
            @RequestParam Long userId
    ) {
        return objectiveQuestionService.getAll(
                programId,
                topicId,
                userId
        );
    }

    @PostMapping("/attempt")
    public ResponseEntity<Void> saveAttempt(
            @Valid @RequestBody SaveAttemptRequest request
    ) {
        objectiveQuestionService.saveAttempt(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/attempts")
    public ResponseEntity<Void> saveAttempts(
            @Valid @RequestBody List<SaveAttemptRequest> requests
    ) {
        objectiveQuestionService.saveAttempts(requests);
        return ResponseEntity.noContent().build();
    }

}