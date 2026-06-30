package com.example.InterviewOne.entity;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigInteger;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionAttempt {

    @Id
    private Long userId;
    private Long questionId;
    private String selectedAnswer;
    private Boolean isCorrect;
    private Integer attemptCount;
    private Instant lastAttemptedAt;
}
