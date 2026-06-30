package com.example.InterviewOne.service;

import com.example.InterviewOne.data.CodingQuestionResponse;
import com.example.InterviewOne.exception.ResourceNotFoundException;
import com.example.InterviewOne.repository.CodingQuestionRepository;
import com.example.InterviewOne.repository.QuestionSolutionRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@AllArgsConstructor
public class CodingQuestionServiceImpl implements CodingQuestionService {

    private final CodingQuestionRepository codingQuestionRepository;
    private final QuestionSolutionRepository questionSolutionRepository;


    @Override
    public CodingQuestionResponse getById(Long questionId, Long userId) {

        var codingQuestion = codingQuestionRepository.findById(questionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Question is not found with " + questionId));

        var questionSolution = questionSolutionRepository.findByQuestionId(questionId);

        codingQuestion.setSolutions(questionSolution);

        return codingQuestion;
    }

    @Override
    public List<CodingQuestionResponse> getAll(Long programId, Long topicId, Long userId, String difficulty) {

        var codingQuestions = codingQuestionRepository.findAll(programId, topicId, userId, difficulty);

        List<Long> questionIds = codingQuestions.stream()
                .map(CodingQuestionResponse::getId)
                .toList();

        var questionSolutions = questionSolutionRepository.findByQuestionIds(questionIds);

        codingQuestions.stream().peek(question -> question.setSolutions(questionSolutions.get(question.getId())));

        return codingQuestions;
    }
}
