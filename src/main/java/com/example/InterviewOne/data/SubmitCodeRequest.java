package com.example.InterviewOne.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmitCodeRequest {
    private Long questionId;
    private String language;
    private String code;
}
