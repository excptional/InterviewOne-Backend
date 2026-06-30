package com.example.InterviewOne.service;

import com.example.InterviewOne.data.Judge0Result;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class Judge0Client {

    @Value("${judge0.base-url}")
    private String baseUrl;

    @Value("${judge0.api-key:}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    public static int languageId(String lang) {
        return switch (lang.toLowerCase()) {
            case "java"       -> 62;
            case "python"     -> 71;
            case "cpp", "c++" -> 54;
            case "c"          -> 50;  // C (GCC 9.2.0)
            case "javascript" -> 63;
            default -> throw new IllegalArgumentException("Unsupported language: " + lang);
        };
    }

    /**
     * Check if result is accepted, using numeric tolerance comparison against expectedOutput.
     * This handles trailing-zero mismatches like "1024.0" vs "1024.00000".
     */
    public boolean isAccepted(Judge0Result result, String expectedOutput) {
        if (result.getStatusId() == 3) return true;   // Judge0 itself said Accepted
        if (result.getStatusId() == 4) {
            // Judge0 said Wrong Answer — could be a formatting/trailing-zero diff, recheck manually
            return numericEquals(result.getStdout(), expectedOutput);
        }
        return false;
    }

    /**
     * Legacy overload (no expected output) — only trusts Judge0's status id == 3.
     */
    public boolean isAccepted(Judge0Result result) {
        return result.getStatusId() == 3;
    }

    /**
     * Compare actual vs expected output line-by-line with numeric tolerance (1e-5).
     * Falls back to trimmed string comparison for non-numeric lines.
     */
    private boolean numericEquals(String actual, String expected) {
        if (actual == null || expected == null) return false;
        String[] actualLines   = actual.trim().split("\\n");
        String[] expectedLines = expected.trim().split("\\n");
        if (actualLines.length != expectedLines.length) return false;
        for (int i = 0; i < actualLines.length; i++) {
            String a = actualLines[i].trim();
            String e = expectedLines[i].trim();
            try {
                double da = Double.parseDouble(a);
                double de = Double.parseDouble(e);
                if (Math.abs(da - de) > 1e-5) return false;
            } catch (NumberFormatException ex) {
                // Non-numeric line — exact string match
                if (!a.equals(e)) return false;
            }
        }
        return true;
    }

    public boolean isWrongAnswer(Judge0Result result)  { return result.getStatusId() == 4; }
    public boolean isTLE(Judge0Result result)          { return result.getStatusId() == 5; }
    public boolean isCompileError(Judge0Result result) { return result.getStatusId() == 6; }

    public String toSubmissionStatus(Judge0Result result) {
        return switch (result.getStatusId()) {
            case 3  -> "Accepted";
            case 4  -> "Wrong Answer";
            case 5  -> "TLE";
            case 6  -> "Compile Error";
            case 7  -> "Runtime Error";
            case 8  -> "MLE";
            default -> "Runtime Error";
        };
    }

    /**
     * Submit one test case to Judge0 and return the polling token.
     * Note: expected_output is intentionally sent as empty — verdict is determined
     * manually in isAccepted(result, expectedOutput) to support numeric tolerance.
     */
    public String submitToken(String code, String language, String stdin,
                              String expectedOutput, int timeLimitSec, int memoryLimitKb) {
        try {
            ObjectNode body = mapper.createObjectNode();
            body.put("source_code",     Base64.getEncoder().encodeToString(code.getBytes()));
            body.put("language_id",     languageId(language));
            body.put("stdin",           Base64.getEncoder().encodeToString(stdin.getBytes()));
            // Send empty expected_output so Judge0 never short-circuits with WA on formatting diffs.
            // The real comparison happens in isAccepted(result, expectedOutput).
            body.put("expected_output", Base64.getEncoder().encodeToString("".getBytes()));
            body.put("cpu_time_limit",  timeLimitSec);
            body.put("memory_limit",    memoryLimitKb);
            body.put("base64_encoded",  true);

            HttpHeaders headers = buildHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            ResponseEntity<String> response = restTemplate.exchange(
                    baseUrl + "/submissions?base64_encoded=true&wait=false",
                    HttpMethod.POST,
                    new HttpEntity<>(body.toString(), headers),
                    String.class
            );

            JsonNode json = mapper.readTree(response.getBody());
            return json.get("token").asText();

        } catch (Exception e) {
            throw new RuntimeException("Judge0 submit failed: " + e.getMessage(), e);
        }
    }

    /**
     * Poll a token until Judge0 finishes processing (max ~12 s).
     */
    public Judge0Result pollResult(String token) {
        HttpHeaders headers = buildHeaders();
        int attempts = 0;

        while (attempts < 10) {
            try {
                ResponseEntity<String> response = restTemplate.exchange(
                        baseUrl + "/submissions/" + token
                                + "?base64_encoded=true",
                        HttpMethod.GET,
                        new HttpEntity<>(headers),
                        String.class
                );

                JsonNode json = mapper.readTree(response.getBody());
                int statusId = json.get("status").get("id").asInt();
                log.info("[judge0 raw] {}", json.toString());

                if (statusId == 1 || statusId == 2) {   // In Queue / Processing
                    Thread.sleep(1200);
                    attempts++;
                    continue;
                }

                Judge0Result result = new Judge0Result();
                result.setStatusId(statusId);
                result.setStatusDesc(json.get("status").get("description").asText());
                String stdout = decode(json, "stdout");
                if (stdout == null) stdout = decode(json, "output");
                result.setStdout(stdout);
                result.setStderr(decode(json, "stderr"));
                result.setCompileOutput(decode(json, "compile_output"));
                result.setTimeSeconds(
                        json.has("time") && !json.get("time").isNull()
                                ? json.get("time").asDouble() : null);
                result.setMemoryKb(
                        json.has("memory") && !json.get("memory").isNull()
                                ? json.get("memory").asInt() : null);
                return result;

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Polling interrupted", e);
            } catch (Exception e) {
                throw new RuntimeException("Judge0 poll failed: " + e.getMessage(), e);
            }
        }
        throw new RuntimeException("Judge0 timed out for token: " + token);
    }

    private String decode(JsonNode node, String field) {
        if (!node.has(field) || node.get(field).isNull()) return null;
        String raw = node.get(field).asText().trim();
        if (raw.isBlank()) return null;
        try {
            String cleaned = raw.replaceAll("[\\s\\n\\r]", "");
            return new String(Base64.getDecoder().decode(cleaned)).trim();
        } catch (Exception e) {
            log.warn("[judge0 decode] field={} decode failed: {}", field, e.getMessage());
            return null;
        }
    }

    private HttpHeaders buildHeaders() {
        HttpHeaders h = new HttpHeaders();
        if (apiKey != null && !apiKey.isBlank()) {
            h.set("X-RapidAPI-Key",  apiKey);
            h.set("X-RapidAPI-Host", "judge0-ce.p.rapidapi.com");
        }
        return h;
    }
}