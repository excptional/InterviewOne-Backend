package com.example.InterviewOne.controller;

import com.example.InterviewOne.data.*;
import com.example.InterviewOne.service.CodeSubmissionService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
public class CodeSubmissionController {

    private final CodeSubmissionService submissionService;

    @PostMapping("/run")
    public ResponseEntity<List<RunCodeResult>> run(@RequestBody RunCodeRequest request) {
        return ResponseEntity.ok(submissionService.run(request));
    }

    @PostMapping
    public ResponseEntity<CodeSubmissionResponse> submit(
            @RequestBody SubmitCodeRequest request,
            @RequestParam Long userId
    ) {
        return ResponseEntity.ok(submissionService.submit(userId, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CodeSubmissionResponse> getById(@PathVariable Long id) {
        return submissionService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<CodeSubmissionResponse>> getByUserAndQuestion(
            @RequestParam Long questionId,
            @RequestParam Long userId
    ) {
        return ResponseEntity.ok(submissionService.findByUserAndQuestion(userId, questionId));
    }
}