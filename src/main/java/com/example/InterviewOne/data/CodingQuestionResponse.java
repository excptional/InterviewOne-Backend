package com.example.InterviewOne.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CodingQuestionResponse {

    private Long id;
    private Long programId;
    private Long topicId;
    private String topic;
    private String title;
    private String slug;
    private String difficulty;
    private String problemStatement;
    private String constraints;
    private String inputFormat;
    private String outputFormat;
    private Integer timeLimitMs;
    private Integer memoryLimitMb;
    private String submissionStatus;
    private Boolean solved;
    private Boolean attempted;
    private LocalDateTime lastSubmittedAt;
    private List<QuestionSolutionResponse> solutions;
}
