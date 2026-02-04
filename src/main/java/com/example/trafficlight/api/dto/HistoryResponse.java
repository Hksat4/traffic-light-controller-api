package com.example.trafficlight.api.dto;

import java.util.List;

public class HistoryResponse {
    private final String intersectionId;
    private final List<HistoryEventResponse> events;

    public HistoryResponse(String intersectionId, List<HistoryEventResponse> events) {
        this.intersectionId = intersectionId;
        this.events = events;
    }

    public String getIntersectionId() { return intersectionId; }
    public List<HistoryEventResponse> getEvents() { return events; }
}
