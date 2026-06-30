package com.example.InterviewOne.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestCaseResponse {
    private Long id;
    private Long questionId;
    private String input;
    private String expectedOutput;
    private String explanation;
    private Boolean isPublic;
    private Integer orderIndex;
}
