package com.example.taskworkflow.service;

import com.example.taskworkflow.client.NotificationAuditClient;
import com.example.taskworkflow.config.TenantContext;
import com.example.taskworkflow.dto.TaskCreateDto;
import com.example.taskworkflow.dto.TaskTransitionDto;
import com.example.taskworkflow.dto.WorkflowCreateDto;
import com.example.taskworkflow.model.Task;
import com.example.taskworkflow.model.Workflow;
import com.example.taskworkflow.repository.TaskRepository;
import com.example.taskworkflow.repository.WorkflowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WorkflowService {
    private final WorkflowRepository workflowRepository;
    private final TaskRepository taskRepository;
    private final NotificationAuditClient notificationAuditClient;

    public WorkflowService(WorkflowRepository workflowRepository,
                           TaskRepository taskRepository,
                           NotificationAuditClient notificationAuditClient) {
        this.workflowRepository = workflowRepository;
        this.taskRepository = taskRepository;
        this.notificationAuditClient = notificationAuditClient;
    }

    @Transactional
    public Workflow createWorkflow(WorkflowCreateDto dto) {
        Long tenantId = TenantContext.getCurrentTenant();
        String userEmail = TenantContext.getCurrentUserEmail();

        Workflow workflow = new Workflow(dto.getName(), tenantId, dto.getStates());
        Workflow saved = workflowRepository.save(workflow);

        notificationAuditClient.logAudit(
                "WORKFLOW_CREATED",
                tenantId,
                userEmail,
                "Created workflow: " + saved.getName() + " (ID: " + saved.getId() + ") with states: " + saved.getStates()
        );

        return saved;
    }

    public List<Workflow> getWorkflows() {
        Long tenantId = TenantContext.getCurrentTenant();
        return workflowRepository.findByTenantId(tenantId);
    }

    public Workflow getWorkflow(Long id) {
        Long tenantId = TenantContext.getCurrentTenant();
        return workflowRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Workflow not found or access denied"));
    }

    @Transactional
    public Task createTask(TaskCreateDto dto) {
        Long tenantId = TenantContext.getCurrentTenant();
        String userEmail = TenantContext.getCurrentUserEmail();

        Workflow workflow = workflowRepository.findByIdAndTenantId(dto.getWorkflowId(), tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Workflow not found or access denied"));

        if (workflow.getStates().isEmpty()) {
            throw new IllegalArgumentException("Workflow must have at least one state to create a task");
        }

        // The first state is the initial state of the workflow
        String initialState = workflow.getStates().get(0);

        Task task = new Task(
                dto.getTitle(),
                dto.getDescription(),
                initialState,
                workflow,
                tenantId,
                dto.getAssigneeEmail(),
                userEmail
        );
        Task saved = taskRepository.save(task);

        // Log Audit Trail
        notificationAuditClient.logAudit(
                "TASK_CREATED",
                tenantId,
                userEmail,
                "Created task: '" + saved.getTitle() + "' (ID: " + saved.getId() + ") under workflow: " + workflow.getName()
        );

        // Send mock notification
        if (saved.getAssigneeEmail() != null && !saved.getAssigneeEmail().isBlank()) {
            notificationAuditClient.logNotification(
                    saved.getAssigneeEmail(),
                    tenantId,
                    "You have been assigned a new task: '" + saved.getTitle() + "' in workflow " + workflow.getName(),
                    "EMAIL"
            );
        }

        return saved;
    }

    @Transactional
    public Task transitionTask(Long taskId, TaskTransitionDto dto) {
        Long tenantId = TenantContext.getCurrentTenant();
        String userEmail = TenantContext.getCurrentUserEmail();

        Task task = taskRepository.findByIdAndTenantId(taskId, tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found or access denied"));

        Workflow workflow = task.getWorkflow();
        String targetState = dto.getState().toUpperCase();

        // Enforce state transitions validation
        if (!workflow.getStates().contains(targetState)) {
            throw new IllegalArgumentException("Invalid state '" + targetState + "' for workflow '" + workflow.getName() + "'. Allowed states: " + workflow.getStates());
        }

        String oldState = task.getCurrentState();
        task.setCurrentState(targetState);
        Task updated = taskRepository.save(task);

        // Log Audit Trail
        notificationAuditClient.logAudit(
                "TASK_TRANSITION",
                tenantId,
                userEmail,
                "Transitioned task ID " + updated.getId() + " from state '" + oldState + "' to '" + targetState + "'"
        );

        // Notify Assignee
        if (updated.getAssigneeEmail() != null && !updated.getAssigneeEmail().isBlank()) {
            notificationAuditClient.logNotification(
                    updated.getAssigneeEmail(),
                    tenantId,
                    "Task '" + updated.getTitle() + "' transitioned to state '" + targetState + "'",
                    "EMAIL"
            );
        }

        return updated;
    }

    public List<Task> getTasks() {
        Long tenantId = TenantContext.getCurrentTenant();
        return taskRepository.findByTenantId(tenantId);
    }

    public Task getTask(Long id) {
        Long tenantId = TenantContext.getCurrentTenant();
        return taskRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found or access denied"));
    }
}
