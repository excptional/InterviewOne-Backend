package com.example.InterviewOne.repository;

import com.example.InterviewOne.data.ProgramResponse;

import java.util.List;
import java.util.Optional;

public interface ProgramRepository {

    Optional<ProgramResponse> findById(Long id, Long userId);

    List<ProgramResponse> findByCompanyId(Long companyId, Long userId);

    List<ProgramResponse> findAll(Long userId);

    List<ProgramResponse> findEnrolledPrograms(Long userId);

    int enroll(Long userId, Long programId);
}