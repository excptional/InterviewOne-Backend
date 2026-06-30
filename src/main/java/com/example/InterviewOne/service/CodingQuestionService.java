package com.example.InterviewOne.service;

import com.example.InterviewOne.data.CodingQuestionResponse;
import java.util.List;

public interface CodingQuestionService {

    CodingQuestionResponse getById(Long questionId, Long userId);

    List<CodingQuestionResponse> getAll(
            Long programId, Long topicId, Long userId, String difficulty);
}
