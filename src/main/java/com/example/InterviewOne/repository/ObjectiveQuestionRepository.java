package com.example.InterviewOne.repository;

import com.example.InterviewOne.data.ObjectiveQuestionResponse;
import com.example.InterviewOne.data.SaveAttemptRequest;

import java.util.List;
import java.util.Optional;

public interface ObjectiveQuestionRepository {

    Optional<ObjectiveQuestionResponse> findById(Long id, Long userId);

    List<ObjectiveQuestionResponse> findAll(
            Long programId, Long topicId, Long userId) ;

    int saveAttempt(SaveAttemptRequest request);

    void saveAttempts(List<SaveAttemptRequest> requests);

}
