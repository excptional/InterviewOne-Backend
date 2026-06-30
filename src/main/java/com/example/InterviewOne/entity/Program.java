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
public class Program {

    @Id
    private Long id;
    private String name;
    private String code;
    private String description;
    private Integer price;
    private Integer discount;
    protected Boolean isRecommended;
}
