package com.example.employeemanagement.batch;

import com.example.employeemanagement.entities.DepartmentEntity;
import com.example.employeemanagement.entities.EmployeeEntity;
import com.example.employeemanagement.repositories.DepartmentRepository;
import com.example.employeemanagement.repositories.EmployeeRepository;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class EmployeeImportProcessor implements ItemProcessor<EmployeeImportRow, EmployeeEntity> {

    private final DepartmentRepository departmentRepository;

    private final EmployeeRepository employeeRepository;

    public EmployeeImportProcessor(DepartmentRepository departmentRepository, EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public EmployeeEntity process(EmployeeImportRow item) {
        DepartmentEntity department = departmentRepository.findById(item.departmentId())
                .orElseThrow(() -> new IllegalArgumentException("Department not found: " +  item.departmentId()));
        if (employeeRepository.existsByEmail(item.email())) {
            return null;
        }
        return new EmployeeEntity(
                item.firstName(),
                item.lastName(),
                item.email(),
                department
        );
    }
}
