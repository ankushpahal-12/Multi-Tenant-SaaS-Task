package com.example.taskworkflow.dto;

import jakarta.validation.constraints.NotBlank;

public class TaskTransitionDto {
    @NotBlank(message = "Target state is required")
    private String state;

    public TaskTransitionDto() {}

    public TaskTransitionDto(String state) {
        this.state = state;
    }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
}
