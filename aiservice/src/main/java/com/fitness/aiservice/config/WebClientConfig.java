package com.fitness.aiservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${gemini.api.url}")
    private String geminiApiUrl;

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }

    @Bean
    public WebClient geminiWebClientService(WebClient.Builder webClientBuilder) {
        return webClientBuilder
                .baseUrl(geminiApiUrl.trim())
                .defaultHeader("Content-Type", "application/json")
                .defaultHeader("X-goog-api-key", geminiApiKey.trim())
                .build();
    }

}
