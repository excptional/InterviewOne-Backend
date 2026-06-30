package com.example.InterviewOne.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CodeSubmissionResponse {
    private Long id;
    private Long userId;
    private Long questionId;
    private String language;
    private String code;
    private String status;
    private Integer passedCount;
    private Integer totalCount;
    private Integer runtimeMs;
    private Integer memoryKb;
    private LocalDateTime submittedAt;
}
