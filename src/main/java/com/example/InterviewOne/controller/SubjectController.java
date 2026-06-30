package com.example.InterviewOne.controller;

import com.example.InterviewOne.data.SubjectResponse;
import com.example.InterviewOne.entity.Subject;
import com.example.InterviewOne.service.SubjectService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subjects")
@AllArgsConstructor
public class SubjectController {

    private final SubjectService subjectService;

    @GetMapping
    public ResponseEntity<List<SubjectResponse>> getAll(
            @RequestParam(required = false) Long userId
    ) {
        return ResponseEntity.ok(subjectService.getAll(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubjectResponse> getById(
            @PathVariable Long id,
            @RequestParam(required = false) Long userId
    ) {
        return ResponseEntity.ok(subjectService.getById(id, userId));
    }

    @GetMapping("/programs/{programId}")
    public ResponseEntity<List<SubjectResponse>> getByProgramId(
            @PathVariable Long programId,
            @RequestParam(required = false) Long userId
    ) {
        return ResponseEntity.ok(subjectService.getByProgramId(programId, userId));
    }
}