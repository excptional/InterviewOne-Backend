package com.example.InterviewOne.service;

import com.example.InterviewOne.data.*;
import com.example.InterviewOne.repository.CodeSubmissionRepositoryImpl;
import com.example.InterviewOne.repository.TestCaseRepositoryImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CodeSubmissionServiceImpl implements CodeSubmissionService {

    private final CodeSubmissionRepositoryImpl submissionRepository;
    private final TestCaseRepositoryImpl testCaseRepository;
    private final Judge0Client judge0Client;


    @Override
    public List<RunCodeResult> run(RunCodeRequest request) {
        List<TestCaseResponse> testCases =
                testCaseRepository.findPublicByQuestionId(request.getQuestionId());

        if (testCases.isEmpty()) return List.of();

        List<String> tokens = new ArrayList<>();
        for (TestCaseResponse tc : testCases) {
            String token = judge0Client.submitToken(
                    request.getCode(),
                    request.getLanguage(),
                    tc.getInput() != null ? tc.getInput() : "",
                    tc.getExpectedOutput() != null ? tc.getExpectedOutput() : "",
                    2,
                    256000
            );
            tokens.add(token);
        }

        List<RunCodeResult> results = new ArrayList<>();
        for (int i = 0; i < tokens.size(); i++) {
            TestCaseResponse tc = testCases.get(i);
            Judge0Result result = judge0Client.pollResult(tokens.get(i));

            log.info("[run] token={} statusId={} statusDesc={} stdout=[{}] stderr=[{}] compileOut=[{}]",
                    tokens.get(i), result.getStatusId(), result.getStatusDesc(),
                    result.getStdout(), result.getStderr(), result.getCompileOutput());

            boolean passed = judge0Client.isAccepted(result, tc.getExpectedOutput());

            // Build error message — compile error > stderr only (WA is not an error)
            String errorMessage = null;
            if (result.getCompileOutput() != null && !result.getCompileOutput().isBlank()) {
                errorMessage = result.getCompileOutput();
            } else if (result.getStderr() != null && !result.getStderr().isBlank()) {
                errorMessage = result.getStderr();
            } else if (judge0Client.isTLE(result)) {
                errorMessage = "Time Limit Exceeded";
            } else if (result.getStatusId() == 8) {
                errorMessage = "Memory Limit Exceeded";
            } else if (result.getStatusId() == 7) {
                errorMessage = "Runtime Error";
            }

            // actualOutput — only real stdout; compile errors/runtime errors go to errorMessage only
            String actualOutput = (result.getStdout() != null && !result.getStdout().isBlank())
                    ? result.getStdout().trim()
                    : null;

            Integer runtimeMs = result.getTimeSeconds() != null
                    ? (int) (result.getTimeSeconds() * 1000) : null;

            results.add(RunCodeResult.builder()
                    .testCaseId(tc.getId())
                    .passed(passed)
                    .input(tc.getInput())
                    .expectedOutput(tc.getExpectedOutput())
                    .actualOutput(actualOutput)
                    .runtimeMs(runtimeMs)
                    .errorMessage(errorMessage)
                    .isPublic(true)
                    .build());
        }

        return results;
    }

    @Override
    public CodeSubmissionResponse submit(Long userId, SubmitCodeRequest request) {

        Long submissionId = submissionRepository.insertSubmissionAndGetId(
                userId, request.getQuestionId(), request.getLanguage(), request.getCode());

        List<TestCaseResponse> testCases =
                testCaseRepository.findAllByQuestionId(request.getQuestionId());

        if (testCases.isEmpty()) {
            submissionRepository.updateSubmissionStatus(submissionId, "No Test Cases", null, null);
            CodeSubmissionResponse empty = submissionRepository.findById(submissionId).orElseThrow();
            empty.setPassedCount(0);
            empty.setTotalCount(0);
            return empty;
        }

        List<String> tokens = new ArrayList<>();
        for (TestCaseResponse tc : testCases) {
            String token = judge0Client.submitToken(
                    request.getCode(),
                    request.getLanguage(),
                    tc.getInput() != null ? tc.getInput() : "",
                    tc.getExpectedOutput() != null ? tc.getExpectedOutput() : "",
                    2,
                    256000
            );
            tokens.add(token);
        }

        int maxRuntimeMs = 0;
        int maxMemoryKb = 0;
        String overallStatus = "Accepted";
        int passedCount = 0;
        int totalCount = testCases.size();

        for (int i = 0; i < tokens.size(); i++) {
            TestCaseResponse tc = testCases.get(i);
            Judge0Result result = judge0Client.pollResult(tokens.get(i));

            log.info("[submit] token={} statusId={} statusDesc={} stdout=[{}] stderr=[{}] compileOut=[{}]",
                    tokens.get(i), result.getStatusId(), result.getStatusDesc(),
                    result.getStdout(), result.getStderr(), result.getCompileOutput());

            boolean passed = judge0Client.isAccepted(result, tc.getExpectedOutput());
            if (passed) {
                passedCount++;
            } else if ("Accepted".equals(overallStatus)) {
                overallStatus = judge0Client.toSubmissionStatus(result);
            }

            if (result.getTimeSeconds() != null) {
                maxRuntimeMs = Math.max(maxRuntimeMs, (int) (result.getTimeSeconds() * 1000));
            }
            if (result.getMemoryKb() != null) {
                maxMemoryKb = Math.max(maxMemoryKb, result.getMemoryKb());
            }
        }

        submissionRepository.updateSubmissionStatus(
                submissionId,
                overallStatus,
                maxRuntimeMs > 0 ? maxRuntimeMs : null,
                maxMemoryKb > 0 ? maxMemoryKb : null
        );

        CodeSubmissionResponse response = submissionRepository.findById(submissionId).orElseThrow();
        response.setPassedCount(passedCount);
        response.setTotalCount(totalCount);
        return response;
    }

    @Override
    public Optional<CodeSubmissionResponse> findById(Long id) {
        return submissionRepository.findById(id);
    }

    @Override
    public List<CodeSubmissionResponse> findByUserAndQuestion(Long userId, Long questionId) {
        return submissionRepository.findByUserAndQuestionId(userId, questionId);
    }
}