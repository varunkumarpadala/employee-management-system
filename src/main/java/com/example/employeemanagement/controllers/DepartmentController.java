package com.example.employeemanagement.controllers;

import com.example.employeemanagement.reponses.DepartmentResponse;
import com.example.employeemanagement.reponses.EmployeeResponse;
import com.example.employeemanagement.repositories.DepartmentRepository;
import com.example.employeemanagement.requests.DepartmentRequest;
import com.example.employeemanagement.services.DepartmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class DepartmentController {

    private final DepartmentService departmentService;

    DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping("/api/departments")
    List<DepartmentResponse> getAllDepartments() {
        return departmentService.getAllDepartments();
    }

    @PostMapping("/api/departments")
    ResponseEntity<DepartmentResponse> createDepartment(@Valid @RequestBody DepartmentRequest department) {
        return ResponseEntity.status(HttpStatus.CREATED).body(departmentService.createDepartment(department));
    }

    @GetMapping("/api/departments/{id}")
    DepartmentResponse getDepartmentById(@PathVariable Long id) {
        return departmentService.getDepartmentById(id);
    }

    @PutMapping("/api/departments/{id}")
    DepartmentResponse updateDepartment(@PathVariable Long id, @Valid @RequestBody DepartmentRequest department) {
        return departmentService.updateDepartment(id, department);
    }

    @DeleteMapping("/api/departments/{id}")
    ResponseEntity<?> deleteDepartmentById(@PathVariable Long id) {
        departmentService.deleteDepartmentById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/departments/{id}/employees")
    List<EmployeeResponse> getAllEmployeesByDepartment(@PathVariable Long id) {
        return departmentService.findEmployeesByDepartment(id);
    }
}
