package com.example.trafficlight.api.dto;

import com.example.trafficlight.domain.Direction;
import com.example.trafficlight.domain.LightColor;
import com.example.trafficlight.service.IntersectionRuntime;

import java.time.Instant;
import java.util.EnumMap;

public class StateResponse {

    private String intersectionId;
    private String name;
    private boolean paused;
    private int currentStepIndex;
    private Instant stepStartedAt;
    private Instant stepEndsAt;
    private long remainingMillis;
    private EnumMap<Direction, LightColor> colors;
    private int sequenceLength;

    public static StateResponse from(IntersectionRuntime.Snapshot s) {
        StateResponse r = new StateResponse();
        r.intersectionId = s.intersectionId();
        r.name = s.name();
        r.paused = s.paused();
        r.currentStepIndex = s.currentStepIndex();
        r.stepStartedAt = s.stepStartedAt();
        r.stepEndsAt = s.stepEndsAt();
        r.remainingMillis = s.remainingMillis();
        r.colors = s.colors();
        r.sequenceLength = s.sequenceLength();
        return r;
    }

    public String getIntersectionId() { return intersectionId; }
    public String getName() { return name; }
    public boolean isPaused() { return paused; }
    public int getCurrentStepIndex() { return currentStepIndex; }
    public Instant getStepStartedAt() { return stepStartedAt; }
    public Instant getStepEndsAt() { return stepEndsAt; }
    public long getRemainingMillis() { return remainingMillis; }
    public EnumMap<Direction, LightColor> getColors() { return colors; }
    public int getSequenceLength() { return sequenceLength; }
}
