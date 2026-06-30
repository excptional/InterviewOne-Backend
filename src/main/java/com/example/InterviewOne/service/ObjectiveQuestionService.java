package com.example.InterviewOne.service;

import com.example.InterviewOne.data.ObjectiveQuestionResponse;
import com.example.InterviewOne.data.SaveAttemptRequest;

import java.util.List;

public interface ObjectiveQuestionService {

    ObjectiveQuestionResponse getById(Long questionId, Long userId);

    List<ObjectiveQuestionResponse> getAll(Long programId, Long topicId, Long userId);

    int saveAttempt(SaveAttemptRequest request);

    void saveAttempts(List<SaveAttemptRequest> requests);
}
