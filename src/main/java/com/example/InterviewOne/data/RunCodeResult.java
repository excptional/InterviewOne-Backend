package com.example.InterviewOne.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RunCodeResult {
    private Long testCaseId;
    private Boolean passed;
    private String input;
    private String expectedOutput;
    private String actualOutput;
    private Integer runtimeMs;
    private String errorMessage;
    private Boolean isPublic;
}
