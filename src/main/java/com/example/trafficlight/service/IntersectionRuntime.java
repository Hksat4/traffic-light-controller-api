package com.example.trafficlight.service;

import com.example.trafficlight.domain.Direction;
import com.example.trafficlight.domain.Intersection;
import com.example.trafficlight.domain.LightColor;
import com.example.trafficlight.domain.SignalStep;
import com.example.trafficlight.service.history.HistoryEvent;
import com.example.trafficlight.service.history.OperationEvent;
import com.example.trafficlight.service.history.StepStartedEvent;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public final class IntersectionRuntime {

    private final Intersection intersection;
    private final TimeProvider timeProvider;
    private final int maxHistoryEvents;

    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    private boolean paused;
    private Instant pausedAt;

    private int currentStepIndex;
    private Instant stepStartedAt;
    private Instant stepEndsAt;
    private EnumMap<Direction, LightColor> currentColors;

    private final Deque<HistoryEvent> history = new ArrayDeque<>();

    public IntersectionRuntime(Intersection intersection, TimeProvider timeProvider, int maxHistoryEvents) {
        this.intersection = Objects.requireNonNull(intersection, "intersection");
        this.timeProvider = Objects.requireNonNull(timeProvider, "timeProvider");
        this.maxHistoryEvents = Math.max(100, maxHistoryEvents);

        applyStep(0);
        addEvent(new OperationEvent(timeProvider.now(), OperationEvent.OperationType.SEQUENCE_CHANGED, "INIT"));
    }

    public String intersectionId() {
        return intersection.id();
    }

    public void tick() {
        lock.writeLock().lock();
        try {
            if (paused) return;

            Instant now = timeProvider.now();
            if (now.isBefore(stepEndsAt)) return;

            List<SignalStep> seq = intersection.sequence();
            int next = (currentStepIndex + 1) % seq.size();
            applyStep(next);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void pause() {
        lock.writeLock().lock();
        try {
            if (paused) return;
            paused = true;
            pausedAt = timeProvider.now();
            addEvent(new OperationEvent(pausedAt, OperationEvent.OperationType.PAUSE, ""));
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void resume() {
        lock.writeLock().lock();
        try {
            if (!paused) return;

            Instant now = timeProvider.now();
            Duration pausedFor = Duration.between(pausedAt, now);
            // Shift end time by pause duration so the remaining time is preserved.
            stepEndsAt = stepEndsAt.plus(pausedFor);

            paused = false;
            pausedAt = null;

            addEvent(new OperationEvent(now, OperationEvent.OperationType.RESUME, ""));
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void setSequence(List<SignalStep> newSequence, String details) {
        lock.writeLock().lock();
        try {
            intersection.setSequence(newSequence);
            addEvent(new OperationEvent(timeProvider.now(), OperationEvent.OperationType.SEQUENCE_CHANGED, details));
            applyStep(0);
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void applyStep(int index) {
        List<SignalStep> seq = intersection.sequence();
        SignalStep step = seq.get(index);

        Instant now = timeProvider.now();
        this.currentStepIndex = index;
        this.stepStartedAt = now;
        this.stepEndsAt = now.plus(step.duration());
        this.currentColors = step.colors();

        addEvent(new StepStartedEvent(now, index, step.duration(), currentColors));
    }

    private void addEvent(HistoryEvent e) {
        history.addLast(e);
        while (history.size() > maxHistoryEvents) history.removeFirst();
    }

    public Snapshot snapshot() {
        lock.readLock().lock();
        try {
            Instant now = timeProvider.now();
            long remainingMs = Math.max(0L, Duration.between(now, stepEndsAt).toMillis());

            return new Snapshot(
                    intersection.id(),
                    intersection.name(),
                    paused,
                    currentStepIndex,
                    stepStartedAt,
                    stepEndsAt,
                    remainingMs,
                    new EnumMap<>(currentColors),
                    intersection.sequence().size()
            );
        } finally {
            lock.readLock().unlock();
        }
    }

    public List<HistoryEvent> history(int limit) {
        lock.readLock().lock();
        try {
            int lim = Math.max(1, limit);
            long skip = Math.max(0, history.size() - lim);
            return history.stream().skip(skip).toList();
        } finally {
            lock.readLock().unlock();
        }
    }

    public record Snapshot(
            String intersectionId,
            String name,
            boolean paused,
            int currentStepIndex,
            Instant stepStartedAt,
            Instant stepEndsAt,
            long remainingMillis,
            EnumMap<Direction, LightColor> colors,
            int sequenceLength
    ) {}
}
