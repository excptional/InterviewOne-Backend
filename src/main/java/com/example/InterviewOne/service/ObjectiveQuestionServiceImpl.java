package com.example.InterviewOne.service;

import com.example.InterviewOne.data.ObjectiveQuestionResponse;
import com.example.InterviewOne.data.SaveAttemptRequest;
import com.example.InterviewOne.exception.ResourceNotFoundException;
import com.example.InterviewOne.repository.ObjectiveQuestionRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ObjectiveQuestionServiceImpl implements ObjectiveQuestionService {

    private final ObjectiveQuestionRepository objectiveQuestionRepository;

    @Override
    public ObjectiveQuestionResponse getById(Long questionId, Long userId) {
        return objectiveQuestionRepository.findById(questionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found: " + questionId));
    }

    @Override
    public List<ObjectiveQuestionResponse> getAll(Long programId, Long topicId, Long userId) {
        return objectiveQuestionRepository.findAll(programId, topicId, userId);
    }

    @Override
    public int saveAttempt(SaveAttemptRequest request) {
        return objectiveQuestionRepository.saveAttempt(request);
    }

    @Override
    public void saveAttempts(List<SaveAttemptRequest> requests) {
        objectiveQuestionRepository.saveAttempts(requests);
    }
}
