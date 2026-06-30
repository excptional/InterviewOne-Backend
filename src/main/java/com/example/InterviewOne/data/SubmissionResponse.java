package com.example.InterviewOne.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmissionResponse {
    private Long id;
    private String status;
    private String language;
    private Integer runtimeMs;
    private Integer memoryKb;
    private LocalDateTime submittedAt;
    private List<TestCaseResultResponse> results;
}
