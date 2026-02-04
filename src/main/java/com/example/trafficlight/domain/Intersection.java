package com.example.trafficlight.domain;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class Intersection {

    private final String id;
    private final String name;
    private final ConflictPolicy conflictPolicy;
    private volatile List<SignalStep> sequence;

    public Intersection(String name, ConflictPolicy conflictPolicy, List<SignalStep> sequence) {
        this.id = UUID.randomUUID().toString();
        this.name = name == null ? "" : name.trim();
        this.conflictPolicy = Objects.requireNonNull(conflictPolicy, "conflictPolicy");
        this.sequence = List.copyOf(Objects.requireNonNull(sequence, "sequence"));
    }

    public String id() { return id; }
    public String name() { return name; }
    public ConflictPolicy conflictPolicy() { return conflictPolicy; }

    public List<SignalStep> sequence() { return sequence; }
    public void setSequence(List<SignalStep> newSequence) {
        this.sequence = List.copyOf(Objects.requireNonNull(newSequence, "newSequence"));
    }
}
