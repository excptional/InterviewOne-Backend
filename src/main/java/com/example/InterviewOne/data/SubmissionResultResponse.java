package com.example.InterviewOne.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SubmissionResultResponse {
    private Long id;
    private Long submissionId;
    private Long testCaseId;
    private Boolean passed;
    private String actualOutput;
    private Integer runtimeMs;
    private String errorMessage;

}
