package com.example.InterviewOne.service;

import com.example.InterviewOne.data.ProgramResponse;

import java.util.List;

public interface ProgramService {

    ProgramResponse getById(Long programId, Long userId);

    List<ProgramResponse> getAll(Long userId);

    List<ProgramResponse> getByCompanyId(Long companyId, Long userId);

    List<ProgramResponse> getEnrolledPrograms(Long userId);

    void enroll(Long programId, Long userId);
}