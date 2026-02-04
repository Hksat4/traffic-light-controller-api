package com.example.trafficlight.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

public class ChangeSequenceRequest {

    @NotNull(message = "steps is required")
    @Valid
    private List<SignalStepDto> steps = new ArrayList<>();

    public List<SignalStepDto> getSteps() { return steps; }
    public void setSteps(List<SignalStepDto> steps) { this.steps = steps; }
}
