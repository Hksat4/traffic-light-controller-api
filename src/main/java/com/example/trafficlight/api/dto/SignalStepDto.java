package com.example.trafficlight.api.dto;

import com.example.trafficlight.domain.Direction;
import com.example.trafficlight.domain.LightColor;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.EnumMap;
import java.util.Map;

public class SignalStepDto {

    @Positive(message = "durationMillis must be > 0")
    private long durationMillis;

    @NotNull(message = "colors is required")
    private Map<Direction, LightColor> colors = new EnumMap<>(Direction.class);

    public long getDurationMillis() { return durationMillis; }
    public void setDurationMillis(long durationMillis) { this.durationMillis = durationMillis; }

    public Map<Direction, LightColor> getColors() { return colors; }
    public void setColors(Map<Direction, LightColor> colors) { this.colors = colors; }
}
