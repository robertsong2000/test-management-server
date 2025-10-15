package com.testmanagement.controller;

import com.testmanagement.dto.TestAgentDto;
import com.testmanagement.entity.TestAgent;
import com.testmanagement.service.TestAgentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/agents")
@CrossOrigin(origins = "*")
public class TestAgentController {

    @Autowired
    private TestAgentService testAgentService;

    @GetMapping
    public ResponseEntity<List<TestAgentDto>> getAllAgents() {
        List<TestAgentDto> agents = testAgentService.getAllAgents();
        return ResponseEntity.ok(agents);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TestAgentDto> getAgentById(@PathVariable String id) {
        return testAgentService.getAgentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<TestAgentDto>> getAgentsByStatus(@PathVariable TestAgent.AgentStatus status) {
        List<TestAgentDto> agents = testAgentService.getAgentsByStatus(status);
        return ResponseEntity.ok(agents);
    }

    @GetMapping("/active")
    public ResponseEntity<List<TestAgentDto>> getActiveAgents() {
        List<TestAgentDto> agents = testAgentService.getActiveAgents();
        return ResponseEntity.ok(agents);
    }

    @PostMapping
    public ResponseEntity<TestAgentDto> createAgent(@Valid @RequestBody TestAgentDto agentDto) {
        TestAgentDto createdAgent = testAgentService.createAgent(agentDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdAgent);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TestAgentDto> updateAgent(
            @PathVariable String id,
            @Valid @RequestBody TestAgentDto agentDto) {
        try {
            TestAgentDto updatedAgent = testAgentService.updateAgent(id, agentDto);
            return ResponseEntity.ok(updatedAgent);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAgent(@PathVariable String id) {
        testAgentService.deleteAgent(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/heartbeat")
    public ResponseEntity<TestAgentDto> heartbeat(@PathVariable String id) {
        try {
            TestAgentDto updatedAgent = testAgentService.updateHeartbeat(id);
            return ResponseEntity.ok(updatedAgent);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<TestAgentDto> getAgentStatus(@PathVariable String id) {
        return testAgentService.getAgentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getAgentStats() {
        // Basic statistics for MVP
        Map<String, Long> stats = Map.of(
            "total", testAgentService.getAllAgents().stream().count(),
            "online", testAgentService.getAgentCountByStatus(TestAgent.AgentStatus.ONLINE),
            "offline", testAgentService.getAgentCountByStatus(TestAgent.AgentStatus.OFFLINE),
            "busy", testAgentService.getAgentCountByStatus(TestAgent.AgentStatus.BUSY),
            "error", testAgentService.getAgentCountByStatus(TestAgent.AgentStatus.ERROR)
        );
        return ResponseEntity.ok(stats);
    }
}