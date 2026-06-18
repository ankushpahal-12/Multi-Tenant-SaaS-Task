package com.example.taskworkflow.controller;

import com.example.taskworkflow.dto.WorkflowCreateDto;
import com.example.taskworkflow.model.Workflow;
import com.example.taskworkflow.service.WorkflowService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/api/workflows")
public class WorkflowController {
    private final WorkflowService workflowService;

    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @PostMapping
    public ResponseEntity<Workflow> createWorkflow(@Valid @RequestBody WorkflowCreateDto dto) {
        return ResponseEntity.ok(workflowService.createWorkflow(dto));
    }

    @GetMapping
    public ResponseEntity<List<Workflow>> getWorkflows() {
        return ResponseEntity.ok(workflowService.getWorkflows());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Workflow> getWorkflowById(@PathVariable Long id) {
        return ResponseEntity.ok(workflowService.getWorkflow(id));
    }
}
