package com.example.trafficlight.service;

import com.example.trafficlight.domain.Direction;
import com.example.trafficlight.domain.LightColor;
import com.example.trafficlight.domain.SignalStep;

import java.time.Duration;
import java.util.List;
import java.util.Map;

public final class DefaultSequences {
    private DefaultSequences() {}

    public static List<SignalStep> defaultFourWaySequence() {
        return List.of(
                step(8000, Map.of(Direction.NORTH, LightColor.GREEN,  Direction.SOUTH, LightColor.GREEN,  Direction.EAST, LightColor.RED,    Direction.WEST, LightColor.RED)),
                step(2000, Map.of(Direction.NORTH, LightColor.YELLOW, Direction.SOUTH, LightColor.YELLOW, Direction.EAST, LightColor.RED,    Direction.WEST, LightColor.RED)),
                step(1000, Map.of(Direction.NORTH, LightColor.RED,    Direction.SOUTH, LightColor.RED,    Direction.EAST, LightColor.RED,    Direction.WEST, LightColor.RED)),
                step(8000, Map.of(Direction.NORTH, LightColor.RED,    Direction.SOUTH, LightColor.RED,    Direction.EAST, LightColor.GREEN,  Direction.WEST, LightColor.GREEN)),
                step(2000, Map.of(Direction.NORTH, LightColor.RED,    Direction.SOUTH, LightColor.RED,    Direction.EAST, LightColor.YELLOW, Direction.WEST, LightColor.YELLOW)),
                step(1000, Map.of(Direction.NORTH, LightColor.RED,    Direction.SOUTH, LightColor.RED,    Direction.EAST, LightColor.RED,    Direction.WEST, LightColor.RED))
        );
    }

    private static SignalStep step(long durationMillis, Map<Direction, LightColor> colors) {
        return new SignalStep(colors, Duration.ofMillis(durationMillis));
    }
}
