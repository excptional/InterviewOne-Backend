package com.example.InterviewOne.service;

import com.example.InterviewOne.data.CompanyResponse;

import java.util.List;

public interface CompanyService {

    CompanyResponse getById(Long id);

    List<CompanyResponse> getAll();
}

