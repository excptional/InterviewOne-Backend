package com.example.InterviewOne.entity;


import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Company {

    @Id
    private Long id;
    private String name;
    private String code;
    private String logoUrl;
    private String description;
    private String salaryOffered;

}

