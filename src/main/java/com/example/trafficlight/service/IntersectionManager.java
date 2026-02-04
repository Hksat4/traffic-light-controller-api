package com.example.trafficlight.service;

import com.example.trafficlight.domain.ConflictPolicy;
import com.example.trafficlight.domain.Intersection;
import com.example.trafficlight.domain.SignalStep;
import com.example.trafficlight.error.NotFoundException;
import com.example.trafficlight.repo.IntersectionRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static com.example.trafficlight.service.DefaultSequences.defaultFourWaySequence;

@Service
public class IntersectionManager {

    private final IntersectionRepository repo;
    private final TimeProvider timeProvider;
    private final SequenceValidator validator;

    private final Map<String, IntersectionRuntime> runtimes = new ConcurrentHashMap<>();

    private final ScheduledExecutorService scheduler;
    private final long tickIntervalMs;
    private final int maxHistoryEvents;

    public IntersectionManager(
            IntersectionRepository repo,
            TimeProvider timeProvider,
            SequenceValidator validator,
            @Value("${traffic.tick-interval-ms:100}") long tickIntervalMs,
            @Value("${traffic.history-max-events:10000}") int maxHistoryEvents
    ) {
        this.repo = repo;
        this.timeProvider = timeProvider;
        this.validator = validator;
        this.tickIntervalMs = Math.max(25, tickIntervalMs);
        this.maxHistoryEvents = Math.max(1000, maxHistoryEvents);

        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r);
            t.setDaemon(true);
            t.setName("traffic-tick");
            return t;
        });
    }

    @PostConstruct
    void start() {
        scheduler.scheduleAtFixedRate(this::tickAllSafely, 0, tickIntervalMs, TimeUnit.MILLISECONDS);
    }

    @PreDestroy
    void stop() {
        scheduler.shutdownNow();
    }

    private void tickAllSafely() {
        for (IntersectionRuntime rt : runtimes.values()) {
            try {
                rt.tick();
            } catch (Exception ignored) {
                // keep simple; production would log/metrics
            }
        }
    }

    public IntersectionRuntime createIntersection(String name, List<SignalStep> sequence) {
        var policy = ConflictPolicy.defaultFourWay();
        List<SignalStep> steps = (sequence == null || sequence.isEmpty()) ? defaultFourWaySequence() : sequence;

        validator.validate(steps, policy);

        Intersection i = new Intersection(name, policy, steps);
        repo.save(i);

        IntersectionRuntime rt = new IntersectionRuntime(i, timeProvider, maxHistoryEvents);
        runtimes.put(i.id(), rt);
        return rt;
    }

    public List<IntersectionRuntime.Snapshot> listSnapshots() {
        return runtimes.values().stream().map(IntersectionRuntime::snapshot).toList();
    }

    public IntersectionRuntime runtimeOrThrow(String id) {
        IntersectionRuntime rt = runtimes.get(id);
        if (rt != null) return rt;
        throw new NotFoundException("Intersection not found: " + id);
    }

    public void pause(String id) { runtimeOrThrow(id).pause(); }
    public void resume(String id) { runtimeOrThrow(id).resume(); }

    public void setSequence(String id, List<SignalStep> newSeq, String details) {
        Intersection intersection = repo.findById(id).orElseThrow(() -> new NotFoundException("Intersection not found: " + id));
        validator.validate(newSeq, intersection.conflictPolicy());
        runtimeOrThrow(id).setSequence(newSeq, details);
    }
}
