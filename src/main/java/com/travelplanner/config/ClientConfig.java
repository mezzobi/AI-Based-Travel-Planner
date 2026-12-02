package com.travelplanner.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record ClientConfig(Gemini gemini, GoogleMaps googleMaps) {

    public String geminiApiKey() {
        return gemini.apiKey();
    }

    public String geminiModel() {
        return gemini.model();
    }

    public String googleMapsApiKey() {
        return googleMaps.apiKey();
    }

    public record Gemini(String apiKey, String model) {
    }

    public record GoogleMaps(String apiKey) {
    }
}
