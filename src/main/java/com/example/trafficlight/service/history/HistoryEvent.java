package com.example.trafficlight.service.history;

import java.time.Instant;

public interface HistoryEvent {
    Instant at();
    String type();
}
