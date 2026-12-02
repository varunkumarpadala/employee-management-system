package com.example.employeemanagement.services;

import com.example.employeemanagement.entities.DepartmentEntity;
import com.example.employeemanagement.entities.EmployeeEntity;
import com.example.employeemanagement.messaging.EmployeeCreatedMessage;
import com.example.employeemanagement.messaging.EmployeeEventPublisher;
import com.example.employeemanagement.reponses.EmployeeResponse;
import com.example.employeemanagement.repositories.DepartmentRepository;
import com.example.employeemanagement.repositories.EmployeeRepository;
import com.example.employeemanagement.requests.EmployeeRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    private final EmployeeEventPublisher employeeEventPublisher;

    public EmployeeService(EmployeeEventPublisher employeeEventPublisher) {
        this.employeeEventPublisher = employeeEventPublisher;
    }

    public List<EmployeeResponse> getEmployees(){
        return employeeRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();

    }

    public EmployeeResponse getEmployeedByID(Long id){
        EmployeeEntity entity = employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Employee not found"
                ));
        return toResponse(entity);

    }

    public EmployeeResponse createEmployee(EmployeeRequest employee) {
        DepartmentEntity departmentEntity = departmentRepository.findById(employee.departmentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Not a valid Department"
                ));
        EmployeeEntity entity = new EmployeeEntity(
                employee.firstName(),
                employee.lastName(),
                employee.email(),
                departmentEntity
        );
        EmployeeEntity response = employeeRepository.save(entity);
        employeeEventPublisher.publishCreated(new EmployeeCreatedMessage(
                response.getId(),
                response.getEmail(),
                response.getDepartment().getId()
        ));
        return toResponse(response);
    }

    @Transactional
    public EmployeeResponse updateEmployee(@Valid @RequestBody EmployeeRequest employee, @PathVariable Long id) {
        EmployeeEntity entity = employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Employee not found"
                ));
        entity.setFirstName(employee.firstName());
        entity.setLastName(employee.lastName());
        entity.setEmail(employee.email());

        return toResponse(entity);
    }

    public void deleteEmployee(@PathVariable Long id) {
        EmployeeEntity entity = employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Employee not found"
                ));
        employeeRepository.delete(entity);
    }

    public EmployeeResponse toResponse(EmployeeEntity entity) {
        return new EmployeeResponse(
                entity.getId(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getEmail(),
                entity.getDepartment().getId(),
                entity.getDepartment().getName()
        );
    }

    public List<EmployeeResponse> searchEmployeeByLastName(String lastName) {
        return employeeRepository.findByLastNameContainingIgnoreCase(lastName)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Page<EmployeeResponse> getEmployeesPageable(Pageable pageable) {
        return employeeRepository.findAll(pageable)
                .map(this::toResponse);
    }

    public Page<EmployeeResponse> searchByLastNamePaged(Pageable pageable, String lastName) {
        return employeeRepository.findByLastNameContainingIgnoreCase(lastName, pageable)
                .map(this::toResponse);
    }
}