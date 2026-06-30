package com.example.InterviewOne.controller;

import com.example.InterviewOne.data.ProgramResponse;
import com.example.InterviewOne.service.ProgramService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/programs")
@AllArgsConstructor
public class ProgramController {

    private final ProgramService programService;

    @GetMapping
    public ResponseEntity<List<ProgramResponse>> getAll(@RequestParam(required = false) Long userId) {
        return ResponseEntity.ok(programService.getAll(userId));
    }

    @GetMapping("/{programId}")
    public ResponseEntity<ProgramResponse> getById(@PathVariable Long programId, @RequestParam(required = false) Long userId) {
        return ResponseEntity.ok(programService.getById(programId, userId));
    }


    @GetMapping("/company/{companyId}")
    public ResponseEntity<List<ProgramResponse>> getByCompanyId(
            @PathVariable Long companyId,
            @RequestParam(required = false) Long userId) {

        return ResponseEntity.ok(
                programService.getByCompanyId(companyId, userId)
        );
    }

    @GetMapping("/enrolled")
    public ResponseEntity<List<ProgramResponse>> getEnrolledPrograms(
            Long userId) {

        return ResponseEntity.ok(
                programService.getEnrolledPrograms(userId)
        );
    }

    @PostMapping("/{programId}/enroll")
    public ResponseEntity<Void> enroll(
            @PathVariable Long programId,
            @RequestParam Long userId
    ) {
        programService.enroll(userId, programId);
        return ResponseEntity.ok().build();
    }

}