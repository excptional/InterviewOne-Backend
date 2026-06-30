package com.example.InterviewOne.controller;

import com.example.InterviewOne.data.CodingQuestionResponse;
import com.example.InterviewOne.service.CodingQuestionService;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coding-questions")
@AllArgsConstructor
public class CodingQuestionController {

    private final CodingQuestionService codingQuestionService;

    @GetMapping("/{questionId}")
    public CodingQuestionResponse getById(
            @PathVariable Long questionId,
            @RequestParam(required = false) Long userId
    ) {

        return codingQuestionService.getById(
                questionId,
                userId
        );
    }

    @GetMapping
    public List<CodingQuestionResponse> getAll(
            @RequestParam(required = false) Long programId,
            @RequestParam(required = false) Long topicId,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) Long userId
    ) {

        return codingQuestionService.getAll(
                programId,
                topicId,
                userId,
                difficulty
        );
    }
}