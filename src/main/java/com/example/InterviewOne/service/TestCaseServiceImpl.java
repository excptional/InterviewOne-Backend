package com.example.InterviewOne.service;

import com.example.InterviewOne.data.TestCaseResponse;
import com.example.InterviewOne.repository.TestCaseRepositoryImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TestCaseServiceImpl implements TestCaseService {

    private final TestCaseRepositoryImpl testCaseRepository;

    @Override
    public List<TestCaseResponse> getAllByQuestionId(Long questionId) {
        return testCaseRepository.findAllByQuestionId(questionId);
    }

    @Override
    public List<TestCaseResponse> getPublicByQuestionId(Long questionId) {
        return testCaseRepository.findPublicByQuestionId(questionId);
    }
}