package com.testmanagement.controller;

import com.testmanagement.dto.TestTaskDto;
import com.testmanagement.entity.TestTask;
import com.testmanagement.service.TestTaskService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/tasks")
@CrossOrigin(origins = "*")
public class TestTaskController {

    @Autowired
    private TestTaskService testTaskService;

    @GetMapping
    public ResponseEntity<List<TestTaskDto>> getAllTasks() {
        List<TestTaskDto> tasks = testTaskService.getAllTasks();
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TestTaskDto> getTaskById(@PathVariable String id) {
        return testTaskService.getTaskById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<TestTaskDto>> getTasksByProjectId(@PathVariable String projectId) {
        List<TestTaskDto> tasks = testTaskService.getTasksByProjectId(projectId);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<TestTaskDto>> getTasksByStatus(@PathVariable TestTask.TaskStatus status) {
        List<TestTaskDto> tasks = testTaskService.getTasksByStatus(status);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<TestTaskDto>> getPendingTasks() {
        List<TestTaskDto> tasks = testTaskService.getPendingTasksByPriority();
        return ResponseEntity.ok(tasks);
    }

    @PostMapping
    public ResponseEntity<TestTaskDto> createTask(@Valid @RequestBody TestTaskDto taskDto) {
        TestTaskDto createdTask = testTaskService.createTask(taskDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TestTaskDto> updateTask(
            @PathVariable String id,
            @Valid @RequestBody TestTaskDto taskDto) {
        try {
            TestTaskDto updatedTask = testTaskService.updateTask(id, taskDto);
            return ResponseEntity.ok(updatedTask);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable String id) {
        testTaskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<TestTaskDto> cancelTask(@PathVariable String id) {
        try {
            TestTaskDto updatedTask = testTaskService.updateTaskStatus(id, TestTask.TaskStatus.CANCELLED);
            return ResponseEntity.ok(updatedTask);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/pause")
    public ResponseEntity<TestTaskDto> pauseTask(@PathVariable String id) {
        // For MVP, we'll use a simple status update
        // In a full implementation, this would send a pause command to the agent
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping("/{id}/resume")
    public ResponseEntity<TestTaskDto> resumeTask(@PathVariable String id) {
        // For MVP, we'll use a simple status update
        // In a full implementation, this would send a resume command to the agent
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getTaskStats() {
        // Basic statistics for MVP
        Map<String, Long> stats = Map.of(
            "total", testTaskService.getAllTasks().stream().count(),
            "pending", testTaskService.getTasksByStatus(TestTask.TaskStatus.PENDING).stream().count(),
            "running", testTaskService.getTasksByStatus(TestTask.TaskStatus.RUNNING).stream().count(),
            "completed", testTaskService.getTasksByStatus(TestTask.TaskStatus.COMPLETED).stream().count(),
            "failed", testTaskService.getTasksByStatus(TestTask.TaskStatus.FAILED).stream().count()
        );
        return ResponseEntity.ok(stats);
    }
}