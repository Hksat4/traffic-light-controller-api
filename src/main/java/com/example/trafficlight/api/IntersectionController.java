package com.example.trafficlight.api;

import com.example.trafficlight.api.dto.*;
import com.example.trafficlight.domain.SignalStep;
import com.example.trafficlight.service.IntersectionManager;
import com.example.trafficlight.service.IntersectionRuntime;
import com.example.trafficlight.service.history.HistoryEvent;
import com.example.trafficlight.service.history.OperationEvent;
import com.example.trafficlight.service.history.StepStartedEvent;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/api/intersections")
public class IntersectionController {

    private final IntersectionManager manager;

    public IntersectionController(IntersectionManager manager) {
        this.manager = manager;
    }

    @PostMapping
    public CreateIntersectionResponse create(@Valid @RequestBody CreateIntersectionRequest request) {
        List<SignalStep> steps = null;
        if (request.getSequence() != null && request.getSequence().getSteps() != null && !request.getSequence().getSteps().isEmpty()) {
            steps = request.getSequence().getSteps().stream().map(this::toDomain).toList();
        }
        IntersectionRuntime rt = manager.createIntersection(request.getName(), steps);
        return new CreateIntersectionResponse(rt.intersectionId());
    }

    @GetMapping
    public List<StateResponse> list() {
        return manager.listSnapshots().stream().map(StateResponse::from).toList();
    }

    @GetMapping("/{id}/state")
    public StateResponse state(@PathVariable String id) {
        return StateResponse.from(manager.runtimeOrThrow(id).snapshot());
    }

    @GetMapping("/{id}/history")
    public HistoryResponse history(@PathVariable String id, @RequestParam(defaultValue = "200") int limit) {
        List<HistoryEventResponse> events = manager.runtimeOrThrow(id).history(limit).stream()
                .map(this::toHistory)
                .toList();
        return new HistoryResponse(id, events);
    }

    @PostMapping("/{id}/commands/pause")
    public void pause(@PathVariable String id) {
        manager.pause(id);
    }

    @PostMapping("/{id}/commands/resume")
    public void resume(@PathVariable String id) {
        manager.resume(id);
    }

    @PostMapping("/{id}/commands/sequence")
    public void changeSequence(@PathVariable String id, @Valid @RequestBody ChangeSequenceRequest request) {
        List<SignalStep> steps = request.getSteps().stream().map(this::toDomain).toList();
        manager.setSequence(id, steps, "Changed via API");
    }

    private SignalStep toDomain(SignalStepDto dto) {
        return new SignalStep(dto.getColors(), Duration.ofMillis(dto.getDurationMillis()));
    }

    private HistoryEventResponse toHistory(HistoryEvent e) {
        if (e instanceof StepStartedEvent s) return HistoryEventResponse.fromStep(s);
        if (e instanceof OperationEvent o) return HistoryEventResponse.fromOp(o);
        return new HistoryEventResponse();
    }
}
