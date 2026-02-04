package com.example.trafficlight.api.dto;

import com.example.trafficlight.domain.Direction;
import com.example.trafficlight.domain.LightColor;
import com.example.trafficlight.service.history.OperationEvent;
import com.example.trafficlight.service.history.StepStartedEvent;

import java.time.Instant;
import java.util.EnumMap;

public class HistoryEventResponse {

    private String type;
    private Instant at;

    // STEP_STARTED fields
    private Integer stepIndex;
    private Long durationMillis;
    private EnumMap<Direction, LightColor> colors;

    // OPERATION fields
    private String operationType;
    private String details;

    public static HistoryEventResponse fromStep(StepStartedEvent e) {
        HistoryEventResponse r = new HistoryEventResponse();
        r.type = e.type();
        r.at = e.at();
        r.stepIndex = e.stepIndex();
        r.durationMillis = e.duration().toMillis();
        r.colors = e.colors();
        return r;
    }

    public static HistoryEventResponse fromOp(OperationEvent e) {
        HistoryEventResponse r = new HistoryEventResponse();
        r.type = e.type();
        r.at = e.at();
        r.operationType = e.operationType().name();
        r.details = e.details();
        return r;
    }

    public String getType() { return type; }
    public Instant getAt() { return at; }
    public Integer getStepIndex() { return stepIndex; }
    public Long getDurationMillis() { return durationMillis; }
    public EnumMap<Direction, LightColor> getColors() { return colors; }
    public String getOperationType() { return operationType; }
    public String getDetails() { return details; }
}
