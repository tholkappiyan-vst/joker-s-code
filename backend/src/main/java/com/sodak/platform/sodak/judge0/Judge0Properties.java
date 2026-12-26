package com.sodak.platform.sodak.judge0;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "sodak.judge0")
public class Judge0Properties {

    private String baseUrl = "http://localhost:2358";
    private String apiKey;
    private int timeoutSeconds = 30;
    private int maxRetries = 3;
}