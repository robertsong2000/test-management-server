package com.testmanagement.repository;

import com.testmanagement.entity.TestAgent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TestAgentRepository extends JpaRepository<TestAgent, String> {

    List<TestAgent> findByStatus(TestAgent.AgentStatus status);

    List<TestAgent> findByStatusOrderByLastHeartbeatDesc(TestAgent.AgentStatus status);

    @Query("SELECT a FROM TestAgent a WHERE a.status = 'ONLINE' AND (a.lastHeartbeat IS NULL OR a.lastHeartbeat < :threshold)")
    List<TestAgent> findInactiveAgents(@Param("threshold") LocalDateTime threshold);

    @Query("SELECT a FROM TestAgent a WHERE a.status = 'ONLINE' AND a.lastHeartbeat > :threshold")
    List<TestAgent> findActiveAgents(@Param("threshold") LocalDateTime threshold);

    long countByStatus(TestAgent.AgentStatus status);
}