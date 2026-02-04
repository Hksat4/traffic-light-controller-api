package com.example.trafficlight.service;

import com.example.trafficlight.domain.ConflictPolicy;
import com.example.trafficlight.domain.Direction;
import com.example.trafficlight.domain.LightColor;
import com.example.trafficlight.domain.SignalStep;
import com.example.trafficlight.error.BadRequestException;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class SequenceValidator {

    private static final Set<Direction> REQUIRED = EnumSet.allOf(Direction.class);

    public void validate(List<SignalStep> steps, ConflictPolicy policy) {
        if (steps == null || steps.isEmpty()) {
            throw new BadRequestException("Sequence must contain at least 1 step");
        }
        for (int i = 0; i < steps.size(); i++) {
            SignalStep step = steps.get(i);
            if (step == null) throw new BadRequestException("Step at index " + i + " is null");

            Duration d = step.duration();
            if (d.isZero() || d.isNegative()) {
                throw new BadRequestException("Step durationMillis must be > 0 at index " + i);
            }

            Map<Direction, LightColor> colors = step.colors();
            if (colors == null || colors.size() != REQUIRED.size() || !colors.keySet().containsAll(REQUIRED)) {
                throw new BadRequestException("Step must define colors for all directions " + REQUIRED + " at index " + i);
            }

            Set<Direction> greens = colors.entrySet().stream()
                    .filter(e -> e.getValue() == LightColor.GREEN)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toSet());

            try {
                policy.validateNoConflictingGreens(greens);
            } catch (IllegalArgumentException ex) {
                throw new BadRequestException("Invalid step " + i + ": " + ex.getMessage());
            }
        }
    }
}
