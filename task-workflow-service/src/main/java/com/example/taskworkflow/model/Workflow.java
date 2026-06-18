package com.example.taskworkflow.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "workflows")
public class Workflow {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Long tenantId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "workflow_states", joinColumns = @JoinColumn(name = "workflow_id"))
    @Column(name = "state")
    private List<String> states;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Workflow() {}

    public Workflow(String name, Long tenantId, List<String> states) {
        this.name = name;
        this.tenantId = tenantId;
        this.states = states;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }

    public List<String> getStates() { return states; }
    public void setStates(List<String> states) { this.states = states; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
