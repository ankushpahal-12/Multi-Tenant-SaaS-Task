package com.example.taskworkflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class WorkflowCreateDto {
    @NotBlank(message = "Workflow name is required")
    private String name;

    @NotEmpty(message = "At least one state is required")
    private List<String> states;

    public WorkflowCreateDto() {}

    public WorkflowCreateDto(String name, List<String> states) {
        this.name = name;
        this.states = states;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<String> getStates() { return states; }
    public void setStates(List<String> states) { this.states = states; }
}
