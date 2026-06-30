package com.example.InterviewOne.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmissionHistoryItem {
    private Long id;
    private String status;
    private String language;
    private Integer runtimeMs;
    private Integer memoryKb;
    private LocalDateTime submittedAt;
}
