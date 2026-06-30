package com.example.InterviewOne.service;

import com.example.InterviewOne.data.CompanyResponse;
import com.example.InterviewOne.data.ProgramResponse;
import com.example.InterviewOne.entity.Company;
import com.example.InterviewOne.exception.ResourceNotFoundException;
import com.example.InterviewOne.repository.CompanyRepository;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;

    @Override
    public CompanyResponse getById(Long id) {

        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
    }

    @Override
    public List<CompanyResponse> getAll() {

        return companyRepository.findAll();
    }
}