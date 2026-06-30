package com.example.InterviewOne.repository;

import com.example.InterviewOne.data.TopicResponse;

import java.util.List;
import java.util.Optional;

public interface TopicRepository {

    Optional<TopicResponse> findById(Long id, Long programId, Long userId);

    List<TopicResponse> findAll();

    List<TopicResponse> findBySubjectId(Long subjectId);

    List<TopicResponse> findBySubjectAndProgramId(Long programId, Long subjectId, Long userId);
}