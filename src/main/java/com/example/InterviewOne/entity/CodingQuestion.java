package com.example.InterviewOne.entity;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CodingQuestion {

    @Id
    private Long id;
    private Long topicId;
    private String title;
    private String slug;
    private String difficulty;
    private String problemStatement;
    private String constraints;
    private String inputFormat;
    private String outputFormat;
    private String solutionCode;
    private String solutionLanguage;
    private Integer timeLimitMs;
    private Integer memoryLimitMb;
    private Boolean isActive;
    private LocalDateTime createdAt;
    
}

