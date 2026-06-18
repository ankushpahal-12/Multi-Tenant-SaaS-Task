package com.example.taskworkflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TaskCreateDto {
    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotNull(message = "Workflow ID is required")
    private Long workflowId;

    private String assigneeEmail;

    public TaskCreateDto() {}

    public TaskCreateDto(String title, String description, Long workflowId, String assigneeEmail) {
        this.title = title;
        this.description = description;
        this.workflowId = workflowId;
        this.assigneeEmail = assigneeEmail;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getWorkflowId() { return workflowId; }
    public void setWorkflowId(Long workflowId) { this.workflowId = workflowId; }

    public String getAssigneeEmail() { return assigneeEmail; }
    public void setAssigneeEmail(String assigneeEmail) { this.assigneeEmail = assigneeEmail; }
}
