package com.example.InterviewOne.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionListItem {
    private Integer id;
    private String title;
    private String slug;
    private String difficulty;
    private Boolean isSolved;
}
