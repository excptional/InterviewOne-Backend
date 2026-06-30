package com.example.InterviewOne.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgramResponse {
    private Long id;
    private String name;
    private Long companyId;
    private String companyName;
    private String code;
    private String description;
    private Boolean enrolled;
    private Integer price;
    private Integer discount;
    private Boolean recommended;
    private Integer totalQuestions;
    private Integer attemptedQuestions;
    private Double percentComplete;
}
