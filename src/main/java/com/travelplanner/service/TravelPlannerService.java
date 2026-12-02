package com.travelplanner.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.travelplanner.config.ClientConfig;
import com.travelplanner.model.PlanRequest;
import com.travelplanner.model.TravelPlan;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Map;

@Service
public class TravelPlannerService {
    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final ClientConfig clientConfig;

    public TravelPlannerService(RestClient.Builder restClientBuilder, ObjectMapper objectMapper,
                                ClientConfig clientConfig) {
        this.restClient = restClientBuilder.baseUrl("https://generativelanguage.googleapis.com").build();
        this.objectMapper = objectMapper;
        this.clientConfig = clientConfig;
    }

    public TravelPlan createPlan(PlanRequest request) {
        String apiKey = clientConfig.geminiApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            throw new GeminiServiceException("Gemini is not configured. Set the GEMINI_API_KEY environment variable.");
        }

        try {
            JsonNode response = restClient.post()
                    .uri("/v1beta/models/{model}:generateContent?key={key}", clientConfig.geminiModel(), apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "contents", new Object[]{Map.of("parts", new Object[]{Map.of("text", buildPrompt(request))})},
                            "generationConfig", Map.of("responseMimeType", "application/json")
                    ))
                    .retrieve()
                    .body(JsonNode.class);

            String generatedJson = response.path("candidates").path(0).path("content").path("parts")
                    .path(0).path("text").asText(null);
            if (generatedJson == null || generatedJson.isBlank()) {
                throw new GeminiServiceException("Gemini returned an empty itinerary. Please try again.");
            }

            TravelPlan plan = objectMapper.readValue(generatedJson, TravelPlan.class);
            if (plan.days() == null || plan.days().isEmpty()) {
                throw new GeminiServiceException("Gemini returned an itinerary without any days. Please try again.");
            }
            return plan;
        } catch (RestClientResponseException exception) {
            throw new GeminiServiceException("Gemini request failed (" + exception.getStatusCode().value()
                    + "). Check your API key and try again.", exception);
        } catch (JsonProcessingException exception) {
            throw new GeminiServiceException("Gemini returned an itinerary in an unreadable format. Please try again.",
                    exception);
        }
    }

    private String buildPrompt(PlanRequest request) {
        String interests = request.interests() == null || request.interests().isBlank()
                ? "No specific interests provided"
                : request.interests().trim();

        return """
                Create a practical travel itinerary for %s.
                Duration: %d days.
                Travel style and budget: %s.
                Interests: %s.
                Return only valid JSON with this exact structure:
                {"destination":"...","overview":"...","days":[{"day":1,"title":"...","activities":[{"time":"09:00","name":"...","description":"...","location":"..."}]}]}
                Include 3 to 5 geographically sensible activities per day, realistic times, and real place names that can be searched on a map.
                Make each day distinct, keep the schedule achievable, and do not include markdown fences.
                """.formatted(request.destination().trim(), request.days(), request.travelStyle().trim(), interests);
    }
}
