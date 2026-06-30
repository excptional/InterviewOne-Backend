package com.example.InterviewOne.entity;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionSolution {
    
    @Id
    private Long id;
    private Long questionId;
    private String language;
    private String starterCode;
    private String solutionCode;
    private String explanation;
}
