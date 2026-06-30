package com.example.InterviewOne.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Judge0Result {
    private int statusId;
    private String statusDesc;
    private String stdout;
    private String stderr;
    private String compileOutput;
    private Double timeSeconds;
    private Integer memoryKb;
}
