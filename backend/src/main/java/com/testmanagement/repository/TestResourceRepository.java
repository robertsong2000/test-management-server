package com.testmanagement.repository;

import com.testmanagement.entity.TestResource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestResourceRepository extends JpaRepository<TestResource, String> {

    List<TestResource> findByType(String type);

    List<TestResource> findByStatus(TestResource.ResourceStatus status);

    List<TestResource> findByTypeAndStatus(String type, TestResource.ResourceStatus status);

    long countByStatus(TestResource.ResourceStatus status);
}