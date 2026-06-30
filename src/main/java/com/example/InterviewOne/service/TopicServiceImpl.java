package com.example.InterviewOne.service;

import com.example.InterviewOne.data.TopicResponse;
import com.example.InterviewOne.exception.ResourceNotFoundException;
import com.example.InterviewOne.repository.TopicRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class TopicServiceImpl implements TopicService {

    private final TopicRepository topicRepository;

    @Override
    public TopicResponse getById(Long topicId, Long programId, Long userId) {
        return topicRepository.findById(topicId, programId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found with id " + topicId));
    }

    @Override
    public List<TopicResponse> getBySubjectAndProgramId(Long programId, Long subjectId, Long userId) {
        return topicRepository.findBySubjectAndProgramId(programId, subjectId, userId);
    }
}