package com.example.taskworkflow.controller;

import com.example.taskworkflow.dto.TaskCreateDto;
import com.example.taskworkflow.dto.TaskTransitionDto;
import com.example.taskworkflow.model.Task;
import com.example.taskworkflow.service.WorkflowService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final WorkflowService workflowService;

    public TaskController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @PostMapping
    public ResponseEntity<Task> createTask(@Valid @RequestBody TaskCreateDto dto) {
        return ResponseEntity.ok(workflowService.createTask(dto));
    }

    @PutMapping("/{id}/transition")
    public ResponseEntity<Task> transitionTask(@PathVariable Long id, @Valid @RequestBody TaskTransitionDto dto) {
        return ResponseEntity.ok(workflowService.transitionTask(id, dto));
    }

    @GetMapping
    public ResponseEntity<List<Task>> getTasks() {
        return ResponseEntity.ok(workflowService.getTasks());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long id) {
        return ResponseEntity.ok(workflowService.getTask(id));
    }
}
