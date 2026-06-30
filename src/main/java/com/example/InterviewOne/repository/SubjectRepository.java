package com.example.InterviewOne.repository;

import com.example.InterviewOne.data.SubjectResponse;

import java.util.List;
import java.util.Optional;

public interface SubjectRepository {

    Optional<SubjectResponse> findById(Long id, Long userId);

    List<SubjectResponse> findByProgramId(Long programId, Long userId);

    List<SubjectResponse> findAll(Long userId);
}