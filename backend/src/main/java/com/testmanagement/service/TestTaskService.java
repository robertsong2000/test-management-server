package com.testmanagement.service;

import com.testmanagement.dto.TestTaskDto;
import com.testmanagement.entity.TestTask;
import com.testmanagement.repository.TestTaskRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TestTaskService {

    @Autowired
    private TestTaskRepository testTaskRepository;

    @Autowired
    private ObjectMapper objectMapper;

    public List<TestTaskDto> getAllTasks() {
        return testTaskRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Optional<TestTaskDto> getTaskById(String id) {
        return testTaskRepository.findById(id)
                .map(this::convertToDto);
    }

    public List<TestTaskDto> getTasksByProjectId(String projectId) {
        return testTaskRepository.findByProjectId(projectId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<TestTaskDto> getTasksByStatus(TestTask.TaskStatus status) {
        return testTaskRepository.findByStatus(status).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public TestTaskDto createTask(TestTaskDto taskDto) {
        TestTask task = convertToEntity(taskDto);
        task = testTaskRepository.save(task);
        return convertToDto(task);
    }

    public TestTaskDto updateTask(String id, TestTaskDto taskDto) {
        TestTask existingTask = testTaskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + id));

        updateEntityFromDto(existingTask, taskDto);
        existingTask = testTaskRepository.save(existingTask);
        return convertToDto(existingTask);
    }

    public void deleteTask(String id) {
        testTaskRepository.deleteById(id);
    }

    public TestTaskDto updateTaskStatus(String id, TestTask.TaskStatus status) {
        TestTask task = testTaskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + id));

        task.setStatus(status);
        task = testTaskRepository.save(task);
        return convertToDto(task);
    }

    public List<TestTaskDto> getPendingTasksByPriority() {
        return testTaskRepository.findPendingTasksByPriority(TestTask.TaskStatus.PENDING).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private TestTaskDto convertToDto(TestTask task) {
        TestTaskDto dto = new TestTaskDto();
        dto.setId(task.getId());
        dto.setName(task.getName());
        dto.setDescription(task.getDescription());
        dto.setProjectId(task.getProjectId());
        dto.setTestType(task.getTestType());
        dto.setPriority(task.getPriority());
        dto.setStatus(task.getStatus());
        dto.setCreatedBy(task.getCreatedBy());

        try {
            if (task.getRequirements() != null) {
                dto.setRequirements(objectMapper.readValue(task.getRequirements(), Map.class));
            }
            if (task.getConfig() != null) {
                dto.setConfig(objectMapper.readValue(task.getConfig(), Map.class));
            }
            if (task.getAssignment() != null) {
                dto.setAssignment(objectMapper.readValue(task.getAssignment(), Map.class));
            }
            if (task.getResult() != null) {
                dto.setResult(objectMapper.readValue(task.getResult(), Map.class));
            }
        } catch (JsonProcessingException e) {
            // Log error and continue with null values
            System.err.println("Error parsing JSON for task " + task.getId() + ": " + e.getMessage());
        }

        return dto;
    }

    private TestTask convertToEntity(TestTaskDto dto) {
        TestTask task = new TestTask();
        task.setId(dto.getId());
        task.setName(dto.getName());
        task.setDescription(dto.getDescription());
        task.setProjectId(dto.getProjectId());
        task.setTestType(dto.getTestType());
        task.setPriority(dto.getPriority());
        task.setStatus(dto.getStatus());
        task.setCreatedBy(dto.getCreatedBy());

        try {
            if (dto.getRequirements() != null) {
                task.setRequirements(objectMapper.writeValueAsString(dto.getRequirements()));
            }
            if (dto.getConfig() != null) {
                task.setConfig(objectMapper.writeValueAsString(dto.getConfig()));
            }
            if (dto.getAssignment() != null) {
                task.setAssignment(objectMapper.writeValueAsString(dto.getAssignment()));
            }
            if (dto.getResult() != null) {
                task.setResult(objectMapper.writeValueAsString(dto.getResult()));
            }
        } catch (JsonProcessingException e) {
            // Log error and continue with null values
            System.err.println("Error serializing JSON for task: " + e.getMessage());
        }

        return task;
    }

    private void updateEntityFromDto(TestTask task, TestTaskDto dto) {
        task.setName(dto.getName());
        task.setDescription(dto.getDescription());
        task.setProjectId(dto.getProjectId());
        task.setTestType(dto.getTestType());
        task.setPriority(dto.getPriority());
        task.setStatus(dto.getStatus());

        try {
            if (dto.getRequirements() != null) {
                task.setRequirements(objectMapper.writeValueAsString(dto.getRequirements()));
            }
            if (dto.getConfig() != null) {
                task.setConfig(objectMapper.writeValueAsString(dto.getConfig()));
            }
            if (dto.getAssignment() != null) {
                task.setAssignment(objectMapper.writeValueAsString(dto.getAssignment()));
            }
            if (dto.getResult() != null) {
                task.setResult(objectMapper.writeValueAsString(dto.getResult()));
            }
        } catch (JsonProcessingException e) {
            // Log error and continue with existing values
            System.err.println("Error serializing JSON for task update: " + e.getMessage());
        }
    }
}