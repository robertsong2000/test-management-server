package com.testmanagement.service;

import com.testmanagement.dto.TestAgentDto;
import com.testmanagement.entity.TestAgent;
import com.testmanagement.repository.TestAgentRepository;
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
public class TestAgentService {

    @Autowired
    private TestAgentRepository testAgentRepository;

    @Autowired
    private ObjectMapper objectMapper;

    public List<TestAgentDto> getAllAgents() {
        return testAgentRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Optional<TestAgentDto> getAgentById(String id) {
        return testAgentRepository.findById(id)
                .map(this::convertToDto);
    }

    public List<TestAgentDto> getAgentsByStatus(TestAgent.AgentStatus status) {
        return testAgentRepository.findByStatus(status).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<TestAgentDto> getActiveAgents() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(1);
        return testAgentRepository.findActiveAgents(threshold).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public TestAgentDto createAgent(TestAgentDto agentDto) {
        TestAgent agent = convertToEntity(agentDto);
        agent = testAgentRepository.save(agent);
        return convertToDto(agent);
    }

    public TestAgentDto updateAgent(String id, TestAgentDto agentDto) {
        TestAgent existingAgent = testAgentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agent not found with id: " + id));

        updateEntityFromDto(existingAgent, agentDto);
        existingAgent = testAgentRepository.save(existingAgent);
        return convertToDto(existingAgent);
    }

    public void deleteAgent(String id) {
        testAgentRepository.deleteById(id);
    }

    public TestAgentDto updateAgentStatus(String id, TestAgent.AgentStatus status) {
        TestAgent agent = testAgentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agent not found with id: " + id));

        agent.setStatus(status);
        agent = testAgentRepository.save(agent);
        return convertToDto(agent);
    }

    public TestAgentDto updateHeartbeat(String id) {
        TestAgent agent = testAgentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agent not found with id: " + id));

        agent.setLastHeartbeat(LocalDateTime.now());
        if (agent.getStatus() == TestAgent.AgentStatus.OFFLINE) {
            agent.setStatus(TestAgent.AgentStatus.ONLINE);
        }
        agent = testAgentRepository.save(agent);
        return convertToDto(agent);
    }

    public void checkInactiveAgents() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(1);
        List<TestAgent> inactiveAgents = testAgentRepository.findInactiveAgents(threshold);

        inactiveAgents.forEach(agent -> {
            agent.setStatus(TestAgent.AgentStatus.OFFLINE);
            testAgentRepository.save(agent);
        });
    }

    public long getAgentCountByStatus(TestAgent.AgentStatus status) {
        return testAgentRepository.countByStatus(status);
    }

    private TestAgentDto convertToDto(TestAgent agent) {
        TestAgentDto dto = new TestAgentDto();
        dto.setId(agent.getId());
        dto.setName(agent.getName());
        dto.setDescription(agent.getDescription());
        dto.setStatus(agent.getStatus());

        try {
            if (agent.getCapabilities() != null) {
                dto.setCapabilities(objectMapper.readValue(agent.getCapabilities(), Map.class));
            }
            if (agent.getCurrentTask() != null) {
                dto.setCurrentTask(objectMapper.readValue(agent.getCurrentTask(), Map.class));
            }
            if (agent.getMetrics() != null) {
                dto.setMetrics(objectMapper.readValue(agent.getMetrics(), Map.class));
            }
        } catch (JsonProcessingException e) {
            // Log error and continue with null values
            System.err.println("Error parsing JSON for agent " + agent.getId() + ": " + e.getMessage());
        }

        return dto;
    }

    private TestAgent convertToEntity(TestAgentDto dto) {
        TestAgent agent = new TestAgent();
        agent.setId(dto.getId());
        agent.setName(dto.getName());
        agent.setDescription(dto.getDescription());
        agent.setStatus(dto.getStatus());

        try {
            if (dto.getCapabilities() != null) {
                agent.setCapabilities(objectMapper.writeValueAsString(dto.getCapabilities()));
            }
            if (dto.getCurrentTask() != null) {
                agent.setCurrentTask(objectMapper.writeValueAsString(dto.getCurrentTask()));
            }
            if (dto.getMetrics() != null) {
                agent.setMetrics(objectMapper.writeValueAsString(dto.getMetrics()));
            }
        } catch (JsonProcessingException e) {
            // Log error and continue with null values
            System.err.println("Error serializing JSON for agent: " + e.getMessage());
        }

        return agent;
    }

    private void updateEntityFromDto(TestAgent agent, TestAgentDto dto) {
        agent.setName(dto.getName());
        agent.setDescription(dto.getDescription());
        agent.setStatus(dto.getStatus());

        try {
            if (dto.getCapabilities() != null) {
                agent.setCapabilities(objectMapper.writeValueAsString(dto.getCapabilities()));
            }
            if (dto.getCurrentTask() != null) {
                agent.setCurrentTask(objectMapper.writeValueAsString(dto.getCurrentTask()));
            }
            if (dto.getMetrics() != null) {
                agent.setMetrics(objectMapper.writeValueAsString(dto.getMetrics()));
            }
        } catch (JsonProcessingException e) {
            // Log error and continue with existing values
            System.err.println("Error serializing JSON for agent update: " + e.getMessage());
        }
    }
}