package com.example.trafficlight.service;

import java.time.Instant;

public final class FakeTimeProvider implements TimeProvider {

    private Instant now = Instant.parse("2026-01-01T00:00:00Z");

    @Override
    public Instant now() {
        return now;
    }

    public void advanceMillis(long ms) {
        now = now.plusMillis(ms);
    }
}
