package com.example.InterviewOne.controller;

import com.example.InterviewOne.data.TestCaseResponse;
import com.example.InterviewOne.service.TestCaseServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/test-cases")
@RequiredArgsConstructor
public class TestCaseController {

    private final TestCaseServiceImpl testCaseService;

    @GetMapping("/question/{questionId}")
    public ResponseEntity<List<TestCaseResponse>> getPublic(@PathVariable Long questionId) {
        return ResponseEntity.ok(testCaseService.getPublicByQuestionId(questionId));
    }

    @GetMapping("/question/{questionId}/all")
    public ResponseEntity<List<TestCaseResponse>> getAll(@PathVariable Long questionId) {
        return ResponseEntity.ok(testCaseService.getAllByQuestionId(questionId));
    }
}