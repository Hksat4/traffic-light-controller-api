package com.example.trafficlight.service.history;

import java.time.Instant;
import java.util.Objects;

public final class OperationEvent implements HistoryEvent {

    public enum OperationType { PAUSE, RESUME, SEQUENCE_CHANGED }

    private final Instant at;
    private final OperationType operationType;
    private final String details;

    public OperationEvent(Instant at, OperationType operationType, String details) {
        this.at = Objects.requireNonNull(at, "at");
        this.operationType = Objects.requireNonNull(operationType, "operationType");
        this.details = details == null ? "" : details;
    }

    @Override public Instant at() { return at; }
    @Override public String type() { return "OPERATION"; }

    public OperationType operationType() { return operationType; }
    public String details() { return details; }
}
