package com.example.trafficlight.service;

import java.time.Instant;

public interface TimeProvider {
    Instant now();
}
