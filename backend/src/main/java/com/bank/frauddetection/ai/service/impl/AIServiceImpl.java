package com.bank.frauddetection.ai.service.impl;

import com.bank.frauddetection.ai.config.GeminiProperties;
import com.bank.frauddetection.ai.dto.*;
import com.bank.frauddetection.ai.service.AIService;
import com.bank.frauddetection.ai.util.PromptBuilder;
import com.bank.frauddetection.entity.FraudAlert;
import com.bank.frauddetection.entity.Transaction;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AIServiceImpl implements AIService {
    private final RestClient restClient;
    private final GeminiProperties properties;
    private final ObjectMapper objectMapper;

    @Override
    public AIAnalysisResponse analyzeTransaction(
            Transaction transaction,
            FraudAlert fraudAlert) {
        String prompt =
                PromptBuilder.buildPrompt(
                        transaction,
                        fraudAlert);
        GeminiRequest request =
                new GeminiRequest(
                        List.of(
                                new GeminiRequest.Content(
                                        List.of(
                                                new GeminiRequest.Part(
                                                        prompt
                                                )
                                        )
                                )
                        )
                );

        GeminiResponse response =
                restClient.post()
                        .uri(
                                "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key="
                                        + properties.getApiKey())
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(request)
                        .retrieve()
                        .body(GeminiResponse.class);

        try {
            if (response == null || response.getCandidates() == null || response.getCandidates().isEmpty()) {
                throw new RuntimeException("No response received from Gemini.");
            }
            String json =
                    response.getCandidates()
                            .get(0)
                            .getContent()
                            .getParts()
                            .get(0)
                            .getText();

            json = json
                    .replace("```json", "")
                    .replace("```", "")
                    .trim();

            return objectMapper.readValue(
                    json,
                    AIAnalysisResponse.class);

        } catch (Exception ex) {

            throw new RuntimeException(
                    "Failed to parse Gemini response",
                    ex);
        }
    }
}