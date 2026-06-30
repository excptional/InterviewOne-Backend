package com.example.InterviewOne.repository;

import com.example.InterviewOne.data.CodeSubmissionResponse;

import java.util.List;
import java.util.Optional;

public interface CodeSubmissionRepository {
    Long insertSubmissionAndGetId(Long userId, Long questionId, String language, String code);
    void updateSubmissionStatus(Long submissionId, String status, Integer runtimeMs, Integer memoryKb);
    Optional<CodeSubmissionResponse> findById(Long id);
    List<CodeSubmissionResponse> findByUserAndQuestionId(Long userId, Long questionId);
}