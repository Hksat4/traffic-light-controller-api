package com.example.trafficlight.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

public class CreateIntersectionRequest {

    @Size(max = 100, message = "name max length is 100")
    private String name;

    @Valid
    private SequenceDto sequence;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public SequenceDto getSequence() { return sequence; }
    public void setSequence(SequenceDto sequence) { this.sequence = sequence; }
}
