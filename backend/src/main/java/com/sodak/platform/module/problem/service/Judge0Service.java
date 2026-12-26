package com.sodak.platform.module.problem.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sodak.platform.common.exception.BusinessException;
import com.sodak.platform.domain.entity.Testcase;
import com.sodak.platform.sodak.judge0.Judge0Properties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class Judge0Service {

    private final Judge0Properties judge0Properties;
    private final WebClient webClient;

    public ExecutionResult executeCode(String sourceCode, Integer languageId, String stdin, Integer timeLimitMs, Integer memoryLimitMb) {
        // Create submission
        SubmissionRequest request = SubmissionRequest.builder()
                .sourceCode(encodeBase64(sourceCode))
                .languageId(languageId)
                .stdin(stdin != null ? encodeBase64(stdin) : null)
                .cpuTimeLimit(timeLimitMs / 1000.0)
                .memoryLimit(memoryLimitMb * 1024L) // Convert MB to KB
                .build();

        String token = createSubmission(request);
        return waitForCompletion(token);
    }

    public boolean verifyAgainstTestcases(ExecutionResult result, List<Testcase> testcases) {
        // This would compare actual output with expected output
        // Simplified for now
        return "Accepted".equals(result.getStatus());
    }

    private String createSubmission(SubmissionRequest request) {
        return webClient.post()
                .uri("/submissions?base64_encoded=true&wait=false")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(SubmissionResponse.class)
                .map(SubmissionResponse::getToken)
                .blockOptional(Duration.ofSeconds(judge0Properties.getTimeoutSeconds()))
                .orElseThrow(() -> new BusinessException("JUDGE0_TIMEOUT", "Submission creation timed out"));
    }

    private ExecutionResult waitForCompletion(String token) {
        int maxRetries = judge0Properties.getMaxRetries();
        int delayMs = 1000;

        for (int i = 0; i < maxRetries; i++) {
            SubmissionDetail detail = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/submissions/{token}")
                            .queryParam("base64_encoded", "true")
                            .queryParam("fields", "stdout,stderr,status,time,memory,compile_output")
                            .build(token))
                    .retrieve()
                    .bodyToMono(SubmissionDetail.class)
                    .blockOptional(Duration.ofSeconds(5))
                    .orElseThrow(() -> new BusinessException("JUDGE0_ERROR", "Failed to get submission details"));

            if (detail.getStatus().getId() > 2) { // 1=In Queue, 2=Processing, 3+=Done
                return ExecutionResult.builder()
                        .status(detail.getStatus().getDescription())
                        .stdout(decodeBase64(detail.getStdout()))
                        .stderr(decodeBase64(detail.getStderr()))
                        .compileOutput(decodeBase64(detail.getCompileOutput()))
                        .time(detail.getTime())
                        .memory(detail.getMemory())
                        .build();
            }

            try {
                Thread.sleep(delayMs);
                delayMs = Math.min(delayMs * 2, 5000); // Exponential backoff
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new BusinessException("INTERRUPTED", "Execution interrupted");
            }
        }

        throw new BusinessException("JUDGE0_TIMEOUT", "Execution timed out after retries");
    }

    private String encodeBase64(String input) {
        return input != null ? Base64.getEncoder().encodeToString(input.getBytes()) : null;
    }

    private String decodeBase64(String input) {
        return input != null ? new String(Base64.getDecoder().decode(input)) : null;
    }

    // DTOs
    @lombok.Data
    @lombok.Builder
    public static class SubmissionRequest {
        @JsonProperty("source_code")
        private String sourceCode;
        @JsonProperty("language_id")
        private Integer languageId;
        private String stdin;
        @JsonProperty("cpu_time_limit")
        private Double cpuTimeLimit;
        @JsonProperty("memory_limit")
        private Long memoryLimit;
    }

    @lombok.Data
    public static class SubmissionResponse {
        private String token;
    }

    @lombok.Data
    public static class SubmissionDetail {
        private String stdout;
        private String stderr;
        @JsonProperty("compile_output")
        private String compileOutput;
        private Status status;
        private Double time;
        private Long memory;
    }

    @lombok.Data
    public static class Status {
        private Integer id;
        private String description;
    }

    @lombok.Data
    @lombok.Builder
    public static class ExecutionResult {
        private String status;
        private String stdout;
        private String stderr;
        private String compileOutput;
        private Double time;
        private Long memory;
    }
}