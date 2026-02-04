package com.example.trafficlight.service.history;

import com.example.trafficlight.domain.Direction;
import com.example.trafficlight.domain.LightColor;

import java.time.Duration;
import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public final class StepStartedEvent implements HistoryEvent {

    private final Instant at;
    private final int stepIndex;
    private final Duration duration;
    private final EnumMap<Direction, LightColor> colors;

    public StepStartedEvent(Instant at, int stepIndex, Duration duration, Map<Direction, LightColor> colors) {
        this.at = Objects.requireNonNull(at, "at");
        this.stepIndex = stepIndex;
        this.duration = Objects.requireNonNull(duration, "duration");
        this.colors = new EnumMap<>(Direction.class);
        this.colors.putAll(Objects.requireNonNull(colors, "colors"));
    }

    @Override public Instant at() { return at; }
    @Override public String type() { return "STEP_STARTED"; }

    public int stepIndex() { return stepIndex; }
    public Duration duration() { return duration; }
    public EnumMap<Direction, LightColor> colors() { return new EnumMap<>(colors); }
}
