package com.testmanagement.dto;

import com.testmanagement.entity.TestTask;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public class TestTaskDto {

    private String id;

    @NotBlank(message = "Name is required")
    private String name;

    private String description;

    @NotBlank(message = "Project ID is required")
    private String projectId;

    @NotBlank(message = "Test type is required")
    private String testType;

    private int priority = 0;

    private TestTask.TaskStatus status = TestTask.TaskStatus.PENDING;

    private Map<String, Object> requirements;

    private Map<String, Object> config;

    private Map<String, Object> assignment;

    private Map<String, Object> result;

    private String createdBy;

    // Constructors
    public TestTaskDto() {}

    public TestTaskDto(String name, String projectId, String testType, String createdBy) {
        this.name = name;
        this.projectId = projectId;
        this.testType = testType;
        this.createdBy = createdBy;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getProjectId() { return projectId; }
    public void setProjectId(String projectId) { this.projectId = projectId; }

    public String getTestType() { return testType; }
    public void setTestType(String testType) { this.testType = testType; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public TestTask.TaskStatus getStatus() { return status; }
    public void setStatus(TestTask.TaskStatus status) { this.status = status; }

    public Map<String, Object> getRequirements() { return requirements; }
    public void setRequirements(Map<String, Object> requirements) { this.requirements = requirements; }

    public Map<String, Object> getConfig() { return config; }
    public void setConfig(Map<String, Object> config) { this.config = config; }

    public Map<String, Object> getAssignment() { return assignment; }
    public void setAssignment(Map<String, Object> assignment) { this.assignment = assignment; }

    public Map<String, Object> getResult() { return result; }
    public void setResult(Map<String, Object> result) { this.result = result; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}