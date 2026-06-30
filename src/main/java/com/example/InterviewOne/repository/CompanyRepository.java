package com.example.InterviewOne.repository;

import com.example.InterviewOne.data.CompanyResponse;
import com.example.InterviewOne.entity.Company;

import java.util.List;
import java.util.Optional;

public interface CompanyRepository {

    Optional<CompanyResponse> findById(Long id);

    List<CompanyResponse> findAll();
}

