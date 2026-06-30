package com.example.InterviewOne.service;

import com.example.InterviewOne.data.*;

import java.util.List;
import java.util.Optional;

public interface CodeSubmissionService {
    List<RunCodeResult> run(RunCodeRequest request);
    CodeSubmissionResponse submit(Long userId, SubmitCodeRequest request);
    Optional<CodeSubmissionResponse> findById(Long id);
    List<CodeSubmissionResponse> findByUserAndQuestion(Long userId, Long questionId);
}