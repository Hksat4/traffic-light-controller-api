package com.example.trafficlight.domain;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ConflictPolicyTest {

    @Test
    void allowsNorthSouthTogether() {
        var p = ConflictPolicy.defaultFourWay();
        assertDoesNotThrow(() -> p.validateNoConflictingGreens(Set.of(Direction.NORTH, Direction.SOUTH)));
    }

    @Test
    void rejectsNorthAndEastTogether() {
        var p = ConflictPolicy.defaultFourWay();
        assertThrows(IllegalArgumentException.class, () -> p.validateNoConflictingGreens(Set.of(Direction.NORTH, Direction.EAST)));
    }

    @Test
    void emptyIsOk() {
        var p = ConflictPolicy.defaultFourWay();
        assertDoesNotThrow(() -> p.validateNoConflictingGreens(Set.of()));
    }
}
