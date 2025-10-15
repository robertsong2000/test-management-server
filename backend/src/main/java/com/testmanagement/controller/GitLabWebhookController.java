package com.testmanagement.controller;

import com.testmanagement.dto.TestTaskDto;
import com.testmanagement.entity.TestTask;
import com.testmanagement.service.TestTaskService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/webhooks")
public class GitLabWebhookController {

    private static final Logger logger = LoggerFactory.getLogger(GitLabWebhookController.class);

    @Autowired
    private TestTaskService testTaskService;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${test-management.gitlab.secret}")
    private String gitlabSecret;

    @PostMapping("/gitlab")
    public ResponseEntity<String> handleGitLabWebhook(
            @RequestBody String payload,
            @RequestHeader("X-Gitlab-Token") String token) {

        try {
            // Verify webhook secret
            if (!gitlabSecret.equals(token)) {
                logger.warn("Invalid GitLab webhook token received");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            JsonNode webhookData = objectMapper.readTree(payload);
            String objectType = webhookData.path("object_kind").asText();

            logger.info("Received GitLab webhook: {}", objectType);

            switch (objectType) {
                case "pipeline":
                    handlePipelineEvent(webhookData);
                    break;
                case "push":
                    handlePushEvent(webhookData);
                    break;
                default:
                    logger.info("Unsupported webhook type: {}", objectType);
            }

            return ResponseEntity.ok("Webhook processed successfully");

        } catch (Exception e) {
            logger.error("Error processing GitLab webhook", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing webhook");
        }
    }

    private void handlePipelineEvent(JsonNode pipelineData) {
        try {
            JsonNode project = pipelineData.path("project");
            JsonNode pipeline = pipelineData.path("object_attributes");
            JsonNode user = pipelineData.path("user");

            String projectId = project.path("id").asText();
            String projectName = project.path("name").asText();
            String pipelineId = pipeline.path("id").asText();
            String status = pipeline.path("status").asText();
            String branch = pipeline.path("ref").asText();
            String triggeredBy = user.path("name").asText();

            logger.info("Pipeline event - Project: {}, Pipeline: {}, Status: {}",
                projectName, pipelineId, status);

            // Create test task for successful pipelines
            if ("success".equals(status)) {
                createTestTaskFromPipeline(projectId, projectName, pipelineId, branch, triggeredBy);
            }

        } catch (Exception e) {
            logger.error("Error handling pipeline event", e);
        }
    }

    private void handlePushEvent(JsonNode pushData) {
        try {
            JsonNode project = pushData.path("project");
            JsonNode user = pushData.path("user");
            String ref = pushData.path("ref").asText();

            String projectId = project.path("id").asText();
            String projectName = project.path("name").asText();
            String branch = ref.replace("refs/heads/", "");
            String pushedBy = user.path("name").asText();

            logger.info("Push event - Project: {}, Branch: {}, User: {}",
                projectName, branch, pushedBy);

            // For MVP, create a test task for pushes to main/master branch
            if ("main".equals(branch) || "master".equals(branch)) {
                createTestTaskFromPush(projectId, projectName, branch, pushedBy);
            }

        } catch (Exception e) {
            logger.error("Error handling push event", e);
        }
    }

    private void createTestTaskFromPipeline(String projectId, String projectName,
                                          String pipelineId, String branch, String triggeredBy) {
        try {
            TestTaskDto task = new TestTaskDto();
            task.setName("Automated Test - " + projectName + " Pipeline #" + pipelineId);
            task.setDescription("Automated test triggered by GitLab pipeline " + pipelineId +
                              " on branch " + branch);
            task.setProjectId(projectId);
            task.setTestType("PIPELINE_TEST");
            task.setPriority(5); // Medium priority
            task.setCreatedBy(triggeredBy);

            // Set requirements
            Map<String, Object> requirements = new HashMap<>();
            requirements.put("pipelineId", pipelineId);
            requirements.put("branch", branch);
            requirements.put("triggeredBy", "gitlab");
            task.setRequirements(requirements);

            // Set configuration
            Map<String, Object> config = new HashMap<>();
            config.put("testSuite", "pipeline-validation");
            config.put("timeout", 3600); // 1 hour
            config.put("environment", "pipeline");
            task.setConfig(config);

            TestTaskDto createdTask = testTaskService.createTask(task);
            logger.info("Created test task from pipeline: {}", createdTask.getId());

        } catch (Exception e) {
            logger.error("Error creating test task from pipeline", e);
        }
    }

    private void createTestTaskFromPush(String projectId, String projectName,
                                       String branch, String pushedBy) {
        try {
            TestTaskDto task = new TestTaskDto();
            task.setName("Automated Test - " + projectName + " Push to " + branch);
            task.setDescription("Automated test triggered by push to " + branch +
                              " by " + pushedBy);
            task.setProjectId(projectId);
            task.setTestType("PUSH_TEST");
            task.setPriority(3); // Lower priority than pipeline tests
            task.setCreatedBy(pushedBy);

            // Set requirements
            Map<String, Object> requirements = new HashMap<>();
            requirements.put("branch", branch);
            requirements.put("triggeredBy", "gitlab");
            task.setRequirements(requirements);

            // Set configuration
            Map<String, Object> config = new HashMap<>();
            config.put("testSuite", "push-validation");
            config.put("timeout", 1800); // 30 minutes
            config.put("environment", "push");
            task.setConfig(config);

            TestTaskDto createdTask = testTaskService.createTask(task);
            logger.info("Created test task from push: {}", createdTask.getId());

        } catch (Exception e) {
            logger.error("Error creating test task from push", e);
        }
    }

    @GetMapping("/gitlab/status")
    public ResponseEntity<Map<String, Object>> getGitLabIntegrationStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("enabled", true);
        status.put("endpoint", "/api/webhooks/gitlab");
        status.put("supportedEvents", java.util.Arrays.asList("pipeline", "push"));
        status.put("configured", gitlabSecret != null && !gitlabSecret.isEmpty());

        return ResponseEntity.ok(status);
    }
}