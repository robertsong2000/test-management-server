package com.testmanagement.dto;

import com.testmanagement.entity.TestAgent;
import jakarta.validation.constraints.NotBlank;

import java.util.Map;

public class TestAgentDto {

    private String id;

    @NotBlank(message = "Name is required")
    private String name;

    private String description;

    private TestAgent.AgentStatus status = TestAgent.AgentStatus.OFFLINE;

    private Map<String, Object> capabilities;

    private Map<String, Object> currentTask;

    private Map<String, Object> metrics;

    // Constructors
    public TestAgentDto() {}

    public TestAgentDto(String name, String description) {
        this.name = name;
        this.description = description;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public TestAgent.AgentStatus getStatus() { return status; }
    public void setStatus(TestAgent.AgentStatus status) { this.status = status; }

    public Map<String, Object> getCapabilities() { return capabilities; }
    public void setCapabilities(Map<String, Object> capabilities) { this.capabilities = capabilities; }

    public Map<String, Object> getCurrentTask() { return currentTask; }
    public void setCurrentTask(Map<String, Object> currentTask) { this.currentTask = currentTask; }

    public Map<String, Object> getMetrics() { return metrics; }
    public void setMetrics(Map<String, Object> metrics) { this.metrics = metrics; }
}