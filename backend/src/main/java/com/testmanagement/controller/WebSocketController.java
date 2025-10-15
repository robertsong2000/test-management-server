package com.testmanagement.controller;

import com.testmanagement.dto.TestTaskDto;
import com.testmanagement.service.TestTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class WebSocketController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private TestTaskService testTaskService;

    @MessageMapping("/task/update")
    public void handleTaskUpdate(@Payload TestTaskDto taskUpdate) {
        // Update task in database
        try {
            testTaskService.updateTask(taskUpdate.getId(), taskUpdate);

            // Broadcast update to all subscribers
            messagingTemplate.convertAndSend("/topic/tasks", taskUpdate);

        } catch (Exception e) {
            System.err.println("Error handling task update: " + e.getMessage());
        }
    }

    public void broadcastTaskUpdate(TestTaskDto task) {
        messagingTemplate.convertAndSend("/topic/tasks", task);
    }

    public void broadcastAgentUpdate(Object agent) {
        messagingTemplate.convertAndSend("/topic/agents", agent);
    }
}