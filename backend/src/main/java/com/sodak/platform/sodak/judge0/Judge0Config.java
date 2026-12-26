package com.sodak.platform.sodak.judge0;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@RequiredArgsConstructor
public class Judge0Config {

    private final Judge0Properties judge0Properties;

    @Bean
    public WebClient webClient() {
        WebClient.Builder builder = WebClient.builder()
                .baseUrl(judge0Properties.getBaseUrl());

        String apiKey = judge0Properties.getApiKey();
        if (apiKey != null && !apiKey.isBlank()) {
            builder.defaultHeader("X-Auth-Token", apiKey);
        }

        return builder.build();
    }
}
