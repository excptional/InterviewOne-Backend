package com.example.InterviewOne.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionSolutionResponse {
    private Long id;
    private Long questionId;
    private String language;
    private String starterCode;
    private String solutionCode;
    private String explanation;
}
