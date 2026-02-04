package com.example.trafficlight.service;

import com.example.trafficlight.domain.ConflictPolicy;
import com.example.trafficlight.domain.Direction;
import com.example.trafficlight.domain.Intersection;
import com.example.trafficlight.domain.LightColor;
import com.example.trafficlight.domain.SignalStep;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class IntersectionRuntimeTest {

    @Test
    void advancesWhenExpired() {
        FakeTimeProvider clock = new FakeTimeProvider();
        var i = new Intersection("X", ConflictPolicy.defaultFourWay(), List.of(
                new SignalStep(Map.of(Direction.NORTH, LightColor.GREEN, Direction.SOUTH, LightColor.GREEN, Direction.EAST, LightColor.RED, Direction.WEST, LightColor.RED), Duration.ofMillis(1000)),
                new SignalStep(Map.of(Direction.NORTH, LightColor.YELLOW, Direction.SOUTH, LightColor.YELLOW, Direction.EAST, LightColor.RED, Direction.WEST, LightColor.RED), Duration.ofMillis(500))
        ));

        var rt = new IntersectionRuntime(i, clock, 1000);
        assertEquals(0, rt.snapshot().currentStepIndex());

        clock.advanceMillis(1200);
        rt.tick();
        assertEquals(1, rt.snapshot().currentStepIndex());
    }

    @Test
    void pauseFreezesAndResumePreservesRemainingTime() {
        FakeTimeProvider clock = new FakeTimeProvider();
        var i = new Intersection("X", ConflictPolicy.defaultFourWay(), List.of(
                new SignalStep(Map.of(Direction.NORTH, LightColor.GREEN, Direction.SOUTH, LightColor.GREEN, Direction.EAST, LightColor.RED, Direction.WEST, LightColor.RED), Duration.ofMillis(1000)),
                new SignalStep(Map.of(Direction.NORTH, LightColor.YELLOW, Direction.SOUTH, LightColor.YELLOW, Direction.EAST, LightColor.RED, Direction.WEST, LightColor.RED), Duration.ofMillis(500))
        ));

        var rt = new IntersectionRuntime(i, clock, 1000);

        // 400ms into step 0
        clock.advanceMillis(400);
        rt.pause();

        // pause for 2000ms (step would have expired if not paused)
        clock.advanceMillis(2000);
        rt.tick();
        assertEquals(0, rt.snapshot().currentStepIndex());

        rt.resume();

        // remaining time should still be ~600ms
        clock.advanceMillis(500);
        rt.tick();
        assertEquals(0, rt.snapshot().currentStepIndex());

        clock.advanceMillis(200);
        rt.tick();
        assertEquals(1, rt.snapshot().currentStepIndex());
    }
}
