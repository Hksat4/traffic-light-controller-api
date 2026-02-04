package com.example.trafficlight.domain;

import java.util.List;
import java.util.Set;

/**
 * Simple policy: directions are partitioned into mutually exclusive GREEN groups.
 * GREEN lights from more than one group at the same time are forbidden.
 */
public final class ConflictPolicy {

    private final List<Set<Direction>> mutuallyExclusiveGreenGroups;

    public ConflictPolicy(List<Set<Direction>> mutuallyExclusiveGreenGroups) {
        if (mutuallyExclusiveGreenGroups == null || mutuallyExclusiveGreenGroups.isEmpty()) {
            throw new IllegalArgumentException("At least one group is required");
        }
        this.mutuallyExclusiveGreenGroups = List.copyOf(mutuallyExclusiveGreenGroups);
    }

    public void validateNoConflictingGreens(Set<Direction> greenDirections) {
        int groupsWithAnyGreen = 0;
        for (Set<Direction> group : mutuallyExclusiveGreenGroups) {
            boolean any = group.stream().anyMatch(greenDirections::contains);
            if (any) groupsWithAnyGreen++;
            if (groupsWithAnyGreen > 1) {
                throw new IllegalArgumentException("Conflicting GREEN directions: " + greenDirections);
            }
        }
    }

    public static ConflictPolicy defaultFourWay() {
        return new ConflictPolicy(List.of(
                Set.of(Direction.NORTH, Direction.SOUTH),
                Set.of(Direction.EAST, Direction.WEST)
        ));
    }
}
