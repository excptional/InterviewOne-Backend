package com.example.InterviewOne.service;

import com.example.InterviewOne.data.TestCaseResponse;
import java.util.List;

public interface TestCaseService {
    List<TestCaseResponse> getAllByQuestionId(Long questionId);
    List<TestCaseResponse> getPublicByQuestionId(Long questionId);
}