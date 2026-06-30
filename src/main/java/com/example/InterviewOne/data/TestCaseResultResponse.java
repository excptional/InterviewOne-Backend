package com.example.InterviewOne.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestCaseResultResponse {
    private Long testCaseId;
    private Boolean isPublic;
    private Boolean passed;
    private String input;
    private String expectedOutput;
    private String actualOutput;
    private Integer runtimeMs;
    private String errorMessage;
}


