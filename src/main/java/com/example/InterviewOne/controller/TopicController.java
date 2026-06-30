package com.example.InterviewOne.controller;

import com.example.InterviewOne.data.TopicResponse;
import com.example.InterviewOne.service.TopicService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/topics")
@AllArgsConstructor
public class TopicController {

    private final TopicService topicService;

    @GetMapping
    public List<TopicResponse> getBySubjectAndProgramId(
            @RequestParam Long programId,
            @RequestParam Long subjectId,
            @RequestParam(required = false) Long userId)
    {
        return topicService.getBySubjectAndProgramId(programId, subjectId, userId);
    }

    @GetMapping("/{topicId}")
    public TopicResponse getById(
            @PathVariable Long topicId,
            @RequestParam(required = false) Long programId,
            @RequestParam(required = false) Long userId
    ) {
        return topicService.getById(topicId, programId, userId);
    }
}