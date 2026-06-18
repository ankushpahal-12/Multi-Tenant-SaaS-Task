package com.example.taskworkflow.repository;

import com.example.taskworkflow.model.Workflow;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WorkflowRepository extends JpaRepository<Workflow, Long> {
    List<Workflow> findByTenantId(Long tenantId);
    Optional<Workflow> findByIdAndTenantId(Long id, Long tenantId);
}
