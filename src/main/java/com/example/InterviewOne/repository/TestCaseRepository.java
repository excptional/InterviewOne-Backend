package com.example.InterviewOne.repository;

import com.example.InterviewOne.data.TestCaseResponse;

import java.util.List;

public interface TestCaseRepository {

    List<TestCaseResponse> findAllByQuestionId(Long questionId);

    List<TestCaseResponse> findPublicByQuestionId(Long questionId);
}
