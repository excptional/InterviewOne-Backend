package com.example.InterviewOne.entity;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TestCase {
    
    @Id
    private Long id;
    private Long questionId;
    private String input;
    private String expectedOutput;
    private Boolean isPublic;
    private Integer orderIndex;
    private String explanation;
}
