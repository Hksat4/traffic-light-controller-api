package com.example.trafficlight.service;

import com.example.trafficlight.domain.ConflictPolicy;
import com.example.trafficlight.domain.Direction;
import com.example.trafficlight.domain.LightColor;
import com.example.trafficlight.domain.SignalStep;
import com.example.trafficlight.error.BadRequestException;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SequenceValidatorTest {

    private final SequenceValidator validator = new SequenceValidator();

    @Test
    void rejectsEmpty() {
        assertThrows(BadRequestException.class, () -> validator.validate(List.of(), ConflictPolicy.defaultFourWay()));
    }

    @Test
    void rejectsMissingDirection() {
        SignalStep step = new SignalStep(
                Map.of(Direction.NORTH, LightColor.GREEN, Direction.SOUTH, LightColor.GREEN, Direction.EAST, LightColor.RED), // WEST missing
                Duration.ofMillis(1000)
        );
        assertThrows(BadRequestException.class, () -> validator.validate(List.of(step), ConflictPolicy.defaultFourWay()));
    }

    @Test
    void rejectsConflictingGreen() {
        SignalStep step = new SignalStep(
                Map.of(Direction.NORTH, LightColor.GREEN, Direction.SOUTH, LightColor.RED, Direction.EAST, LightColor.GREEN, Direction.WEST, LightColor.RED),
                Duration.ofMillis(1000)
        );
        assertThrows(BadRequestException.class, () -> validator.validate(List.of(step), ConflictPolicy.defaultFourWay()));
    }

    @Test
    void acceptsValid() {
        SignalStep step = new SignalStep(
                Map.of(Direction.NORTH, LightColor.GREEN, Direction.SOUTH, LightColor.GREEN, Direction.EAST, LightColor.RED, Direction.WEST, LightColor.RED),
                Duration.ofMillis(1000)
        );
        assertDoesNotThrow(() -> validator.validate(List.of(step), ConflictPolicy.defaultFourWay()));
    }
}
