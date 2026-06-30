package com.example.InterviewOne.entity;

import jakarta.persistence.Entity;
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
public class CodeSubmission {

    @Id
    private Long id;
    private Long userId;
    private Long questionId;
    private String language;
    private String code;
    private String status;
    private Integer runtimeMs;
    private Integer memoryKb;
    private LocalDateTime submittedAt;

}
