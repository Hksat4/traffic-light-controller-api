package com.example.trafficlight.domain;

import java.time.Duration;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public final class SignalStep {

    private final EnumMap<Direction, LightColor> colors;
    private final Duration duration;

    public SignalStep(Map<Direction, LightColor> colors, Duration duration) {
        Objects.requireNonNull(colors, "colors");
        Objects.requireNonNull(duration, "duration");

        this.colors = new EnumMap<>(Direction.class);
        this.colors.putAll(colors);
        this.duration = duration;
    }

    public EnumMap<Direction, LightColor> colors() {
        return new EnumMap<>(colors);
    }

    public Duration duration() {
        return duration;
    }
}
