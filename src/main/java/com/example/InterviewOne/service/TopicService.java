package com.example.InterviewOne.service;

import com.example.InterviewOne.data.TopicResponse;

import java.util.List;

public interface TopicService {

    TopicResponse getById(Long topicId, Long programId, Long userId);

    List<TopicResponse> getBySubjectAndProgramId(Long programId, Long subjectId, Long userId);
}