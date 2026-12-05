package com.fitness.aiservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Slf4j
public class GeminiService {

    private final WebClient geminiWebClientService;
    private final String geminiApiUrl;
    private final List<String> fallbackModels;
    private final int maxAttempts;

    public GeminiService(
            WebClient geminiWebClientService,
            @Value("${gemini.api.url}") String geminiApiUrl,
            @Value("${gemini.api.fallback-models}") List<String> fallbackModels,
            @Value("${gemini.api.max-attempts}") int maxAttempts) {
        this.geminiWebClientService = geminiWebClientService;
        this.geminiApiUrl = geminiApiUrl.trim();
        this.fallbackModels = fallbackModels;
        this.maxAttempts = maxAttempts;
    }

    public String getAnswer(String question) {
        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(Map.of("text", question)))
                ),
                "generationConfig", Map.of(
                        "responseMimeType", "application/json"
                )
        );

        WebClientResponseException lastError = null;
        for (String url : candidateUrls()) {
            for (int attempt = 1; attempt <= maxAttempts; attempt++) {
                try {
                    log.info("Calling Gemini (attempt {}/{}): {}", attempt, maxAttempts, sanitize(url));
                    return geminiWebClientService
                            .post()
                            .uri(URI.create(url))
                            .bodyValue(requestBody)
                            .retrieve()
                            .bodyToMono(String.class)
                            .block();
                } catch (WebClientResponseException ex) {
                    lastError = ex;
                    log.warn("Gemini call failed with {} for {}: {}",
                            ex.getStatusCode(), sanitize(url), ex.getResponseBodyAsString());
                    if (!isRetryable(ex.getStatusCode()) || attempt == maxAttempts) {
                        break;
                    }
                    sleep(Duration.ofSeconds((long) Math.pow(2, attempt)));
                }
            }
        }
        if (lastError != null) {
            throw lastError;
        }
        throw new IllegalStateException("Gemini returned an empty response");
    }

    private boolean isRetryable(HttpStatusCode status) {
        return status.value() == 429 || status.is5xxServerError();
    }

    private List<String> candidateUrls() {
        Set<String> urls = new LinkedHashSet<>();
        urls.add(geminiApiUrl);
        String currentModel = extractModel(geminiApiUrl);
        if (currentModel == null) {
            return new ArrayList<>(urls);
        }
        for (String model : fallbackModels) {
            if (model != null && !model.isBlank()) {
                urls.add(geminiApiUrl.replace(currentModel, model.trim()));
            }
        }
        return new ArrayList<>(urls);
    }

    private String extractModel(String url) {
        int modelsIdx = url.indexOf("/models/");
        int generateIdx = url.indexOf(":generateContent");
        if (modelsIdx < 0 || generateIdx < 0 || generateIdx <= modelsIdx) {
            return null;
        }
        return url.substring(modelsIdx + "/models/".length(), generateIdx);
    }

    private String sanitize(String url) {
        return url.replaceAll("([?&]key=)[^&]+", "$1***");
    }

    private void sleep(Duration duration) {
        try {
            Thread.sleep(duration.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting to retry Gemini", e);
        }
    }
}
