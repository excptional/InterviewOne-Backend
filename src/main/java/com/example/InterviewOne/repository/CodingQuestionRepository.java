package com.example.InterviewOne.repository;

import com.example.InterviewOne.data.CodingQuestionResponse;

import java.util.List;
import java.util.Optional;

public interface CodingQuestionRepository {

    Optional<CodingQuestionResponse> findById(Long questionId, Long userId);

    List<CodingQuestionResponse> findAll(
            Long programId, Long topicId, Long userId, String difficulty);

}
