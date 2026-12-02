package com.example.employeemanagement.controllers;

import com.example.employeemanagement.reponses.EmployeeResponse;
import com.example.employeemanagement.requests.EmployeeRequest;
import com.example.employeemanagement.services.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping("/api/employees")
    public List<EmployeeResponse> getEmployees() {
        return employeeService.getEmployees();
    }

    @GetMapping("/api/employees/{id}")
    public EmployeeResponse getEmployeeByID(@PathVariable Long id) {
        return employeeService.getEmployeedByID(id);
    }

    @PostMapping("/api/employees")
    public ResponseEntity<EmployeeResponse> createEmployee(@Valid @RequestBody EmployeeRequest employee) {
        EmployeeResponse resultEmployeeResponse = employeeService.createEmployee(employee);
        return ResponseEntity.status(HttpStatus.CREATED).body(resultEmployeeResponse);
    }

    @PutMapping("/api/employees/{id}")
    public EmployeeResponse updateEmployee(@Valid @RequestBody EmployeeRequest employee, @PathVariable Long id) {
        return employeeService.updateEmployee(employee, id);
    }

    @DeleteMapping("/api/employees/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/employees/search")
    public List<EmployeeResponse> searchEmployees(@RequestParam String lastName) {
        return employeeService.searchEmployeeByLastName(lastName);
    }

    @GetMapping("/api/employees/paged")
    public Page<EmployeeResponse> getEmployeesPaged(Pageable pageable) {
        return employeeService.getEmployeesPageable(pageable);
    }

    @GetMapping("/api/employees/search/paged")
    public Page<EmployeeResponse> searchEmployeesPaged(Pageable pageable, @RequestParam String lastName) {
        return employeeService.searchByLastNamePaged(pageable, lastName);
    }
}
