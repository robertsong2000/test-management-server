package com.testmanagement.repository;

import com.testmanagement.entity.TestResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestResultRepository extends JpaRepository<TestResult, String> {

    List<TestResult> findByTaskId(String taskId);

    List<TestResult> findByAgentId(String agentId);

    List<TestResult> findByStatus(TestResult.ResultStatus status);

    List<TestResult> findByTaskIdOrderByCreatedAtDesc(String taskId);

    long countByStatus(TestResult.ResultStatus status);
}