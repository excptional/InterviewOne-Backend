package com.example.InterviewOne.service;

import com.example.InterviewOne.data.SubjectResponse;

import java.util.List;

public interface SubjectService {

    SubjectResponse getById(Long subjectId, Long userId);

    List<SubjectResponse> getAll(Long userId);

    List<SubjectResponse> getByProgramId(Long programId, Long userId);
}