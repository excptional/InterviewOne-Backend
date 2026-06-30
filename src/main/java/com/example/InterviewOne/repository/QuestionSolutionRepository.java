package com.example.InterviewOne.repository;

import com.example.InterviewOne.data.QuestionSolutionResponse;
import java.util.List;
import java.util.Map;

public interface QuestionSolutionRepository {

    List<QuestionSolutionResponse> findByQuestionId(Long questionId);

    Map<Long, List<QuestionSolutionResponse>> findByQuestionIds(List<Long> questionIds);
}
