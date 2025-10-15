package com.testmanagement.repository;

import com.testmanagement.entity.TestTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestTaskRepository extends JpaRepository<TestTask, String> {

    List<TestTask> findByProjectId(String projectId);

    List<TestTask> findByStatus(TestTask.TaskStatus status);

    List<TestTask> findByStatusOrderByPriorityDesc(TestTask.TaskStatus status);

    List<TestTask> findByProjectIdAndStatus(String projectId, TestTask.TaskStatus status);

    @Query("SELECT t FROM TestTask t WHERE t.status = :status ORDER BY t.priority DESC, t.createdAt ASC")
    List<TestTask> findPendingTasksByPriority(@Param("status") TestTask.TaskStatus status);

    long countByStatus(TestTask.TaskStatus status);
}