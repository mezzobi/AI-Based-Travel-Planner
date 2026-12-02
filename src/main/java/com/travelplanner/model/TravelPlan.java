package com.travelplanner.model;

import java.util.List;

public record TravelPlan(String destination, String overview, List<DayPlan> days) {
    public record DayPlan(int day, String title, List<Activity> activities) {
    }

    public record Activity(String time, String name, String description, String location) {
    }
}
