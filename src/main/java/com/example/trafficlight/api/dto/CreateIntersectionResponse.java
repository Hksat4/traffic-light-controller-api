package com.example.trafficlight.api.dto;

public class CreateIntersectionResponse {
    private final String intersectionId;

    public CreateIntersectionResponse(String intersectionId) {
        this.intersectionId = intersectionId;
    }

    public String getIntersectionId() { return intersectionId; }
}
