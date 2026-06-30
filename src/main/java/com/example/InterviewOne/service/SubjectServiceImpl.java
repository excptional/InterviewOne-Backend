package com.example.InterviewOne.service;

import com.example.InterviewOne.data.SubjectResponse;
import com.example.InterviewOne.exception.ResourceNotFoundException;
import com.example.InterviewOne.repository.SubjectRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class SubjectServiceImpl implements SubjectService {

    private final SubjectRepository subjectRepository;

    @Override
    public SubjectResponse getById(Long subjectId, Long userId) {
        return subjectRepository.findById(subjectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id: " + subjectId));
    }

    @Override
    public List<SubjectResponse> getAll(Long userId) {
        return subjectRepository.findAll(userId);
    }

    @Override
    public List<SubjectResponse> getByProgramId(Long programId, Long userId) {
        return subjectRepository.findByProgramId(programId, userId);
    }
}