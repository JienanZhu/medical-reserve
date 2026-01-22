package com.cloud.doctor.repository;

import com.cloud.doctor.domain.Department;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    List<Department> findByCategory(String category);
}
