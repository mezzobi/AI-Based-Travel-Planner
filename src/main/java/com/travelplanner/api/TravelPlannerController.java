package com.travelplanner.api;

import com.travelplanner.config.ClientConfig;
import com.travelplanner.model.PlanRequest;
import com.travelplanner.model.TravelPlan;
import com.travelplanner.service.TravelPlannerService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TravelPlannerController {
    private final TravelPlannerService travelPlannerService;
    private final ClientConfig clientConfig;

    public TravelPlannerController(TravelPlannerService travelPlannerService, ClientConfig clientConfig) {
        this.travelPlannerService = travelPlannerService;
        this.clientConfig = clientConfig;
    }

    @PostMapping("/plans")
    public TravelPlan createPlan(@Valid @RequestBody PlanRequest request) {
        return travelPlannerService.createPlan(request);
    }

    @GetMapping("/config")
    public PublicConfig getConfig() {
        return new PublicConfig(clientConfig.googleMapsApiKey());
    }

    public record PublicConfig(String googleMapsApiKey) {
    }
}
