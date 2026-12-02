package com.example.employeemanagement.repositories;

import com.example.employeemanagement.entities.EmployeeEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<EmployeeEntity, Long> {
    public List<EmployeeEntity> findByLastNameContainingIgnoreCase(String firstName);
    Page<EmployeeEntity> findByLastNameContainingIgnoreCase(String lastName, Pageable pageable);

    boolean existsByDepartment_Id(Long departmentId);
    List<EmployeeEntity> findByDepartment_Id(Long departmentId);

    boolean existsByEmail(String email);

}
