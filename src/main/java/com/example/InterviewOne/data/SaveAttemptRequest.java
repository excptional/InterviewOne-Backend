package com.example.InterviewOne.data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaveAttemptRequest {

    @NotNull(message = "userId is required")
    private Long userId;

    @NotNull(message = "questionId is required")
    private Long questionId;

    @NotBlank(message = "selectedAnswer is required")
    private String selectedAnswer;

    @NotNull(message = "isCorrect is required")
    private Boolean isCorrect;
}
