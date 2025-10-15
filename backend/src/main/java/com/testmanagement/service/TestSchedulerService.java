package com.testmanagement.service;

import com.testmanagement.dto.TestAgentDto;
import com.testmanagement.dto.TestTaskDto;
import com.testmanagement.entity.TestAgent;
import com.testmanagement.entity.TestTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class TestSchedulerService {

    @Autowired
    private TestTaskService testTaskService;

    @Autowired
    private TestAgentService testAgentService;

    @Scheduled(fixedDelayString = "${test-management.scheduling.interval}")
    public void scheduleTasks() {
        try {
            // Get pending tasks ordered by priority
            List<TestTaskDto> pendingTasks = testTaskService.getPendingTasksByPriority();

            // Get active agents
            List<TestAgentDto> activeAgents = testAgentService.getActiveAgents();

            // Filter out busy agents
            List<TestAgentDto> availableAgents = activeAgents.stream()
                    .filter(agent -> agent.getStatus() == TestAgent.AgentStatus.ONLINE)
                    .toList();

            for (TestTaskDto task : pendingTasks) {
                if (availableAgents.isEmpty()) {
                    break; // No available agents
                }

                // Find suitable agent for the task
                Optional<TestAgentDto> selectedAgent = findSuitableAgent(availableAgents, task);

                if (selectedAgent.isPresent()) {
                    assignTaskToAgent(task, selectedAgent.get());
                    availableAgents.remove(selectedAgent.get());
                }
            }
        } catch (Exception e) {
            System.err.println("Error in task scheduling: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Scheduled(fixedDelayString = "${test-management.agent.heartbeat-timeout}")
    public void checkAgentHeartbeats() {
        testAgentService.checkInactiveAgents();
    }

    private Optional<TestAgentDto> findSuitableAgent(List<TestAgentDto> agents, TestTaskDto task) {
        // Simple scheduling algorithm for MVP
        // In a full implementation, this would consider task requirements, agent capabilities, etc.

        return agents.stream()
                .filter(agent -> isAgentSuitableForTask(agent, task))
                .findFirst();
    }

    private boolean isAgentSuitableForTask(TestAgentDto agent, TestTaskDto task) {
        // Basic suitability check for MVP
        // In a full implementation, this would check:
        // - Agent capabilities match task requirements
        // - Agent has required hardware/software
        // - Agent supports the test type

        return agent.getStatus() == TestAgent.AgentStatus.ONLINE;
    }

    private void assignTaskToAgent(TestTaskDto task, TestAgentDto agent) {
        try {
            // Update task status and assignment
            Map<String, Object> assignment = new HashMap<>();
            assignment.put("agentId", agent.getId());
            assignment.put("agentName", agent.getName());
            assignment.put("assignedAt", LocalDateTime.now().toString());
            assignment.put("startedAt", LocalDateTime.now().toString());

            task.setAssignment(assignment);
            task.setStatus(TestTask.TaskStatus.RUNNING);

            testTaskService.updateTask(task.getId(), task);

            // Update agent current task
            Map<String, Object> currentTask = new HashMap<>();
            currentTask.put("taskId", task.getId());
            currentTask.put("taskName", task.getName());
            currentTask.put("startedAt", LocalDateTime.now().toString());
            currentTask.put("progress", 0);

            agent.setCurrentTask(currentTask);
            agent.setStatus(TestAgent.AgentStatus.BUSY);

            testAgentService.updateAgent(agent.getId(), agent);

            System.out.println("Task " + task.getId() + " assigned to agent " + agent.getId());

        } catch (Exception e) {
            System.err.println("Error assigning task to agent: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void completeTask(String taskId, boolean success, String result) {
        try {
            TestTaskDto task = testTaskService.getTaskById(taskId)
                    .orElseThrow(() -> new RuntimeException("Task not found: " + taskId));

            // Update task status
            task.setStatus(success ? TestTask.TaskStatus.COMPLETED : TestTask.TaskStatus.FAILED);

            if (result != null) {
                Map<String, Object> resultMap = new HashMap<>();
                resultMap.put("status", success ? "PASS" : "FAIL");
                resultMap.put("message", result);
                resultMap.put("completedAt", LocalDateTime.now().toString());
                task.setResult(resultMap);
            }

            testTaskService.updateTask(taskId, task);

            // Clear agent current task
            if (task.getAssignment() != null && task.getAssignment().containsKey("agentId")) {
                String agentId = (String) task.getAssignment().get("agentId");
                Optional<TestAgentDto> agentOpt = testAgentService.getAgentById(agentId);

                if (agentOpt.isPresent()) {
                    TestAgentDto agent = agentOpt.get();
                    agent.setCurrentTask(null);
                    agent.setStatus(TestAgent.AgentStatus.ONLINE);
                    testAgentService.updateAgent(agentId, agent);
                }
            }

            System.out.println("Task " + taskId + " completed with status: " +
                (success ? "SUCCESS" : "FAILED"));

        } catch (Exception e) {
            System.err.println("Error completing task: " + e.getMessage());
            e.printStackTrace();
        }
    }
}