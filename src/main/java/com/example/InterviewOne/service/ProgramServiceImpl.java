package com.example.InterviewOne.service;

import com.example.InterviewOne.data.ProgramResponse;
import com.example.InterviewOne.exception.ResourceNotFoundException;
import com.example.InterviewOne.repository.ProgramRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ProgramServiceImpl implements ProgramService {

    private final ProgramRepository programRepository;

    @Override
    public ProgramResponse getById(Long programId, Long userId) {
        return programRepository.findById(programId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Program not found with id " + programId));
    }

    @Override
    public List<ProgramResponse> getAll(Long userId) {
        return programRepository.findAll(userId);
    }

    @Override
    public List<ProgramResponse> getByCompanyId(Long companyId, Long userId) {
        return programRepository.findByCompanyId(companyId, userId);
    }

    @Override
    public List<ProgramResponse> getEnrolledPrograms(Long userId) {
        return programRepository.findEnrolledPrograms(userId);
    }

    @Override
    public void enroll(Long programId, Long userId) {
        programRepository.enroll(userId, programId);
    }
}