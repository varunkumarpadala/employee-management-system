package com.example.employeemanagement.services;

import com.example.employeemanagement.entities.DepartmentEntity;
import com.example.employeemanagement.reponses.DepartmentResponse;
import com.example.employeemanagement.reponses.EmployeeResponse;
import com.example.employeemanagement.repositories.DepartmentRepository;
import com.example.employeemanagement.repositories.EmployeeRepository;
import com.example.employeemanagement.requests.DepartmentRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DepartmentService {
    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private EmployeeService employeeService;

    public List<DepartmentResponse> getAllDepartments(){
        return departmentRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public DepartmentResponse getDepartmentById(Long id){
        return toResponse(departmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Department with id " + id + " not found"
                )));
    }

    public DepartmentResponse createDepartment(DepartmentRequest department) {
        DepartmentEntity entity = new DepartmentEntity(department.name());
        return toResponse(departmentRepository.save(entity));
    }

    @Transactional
    public DepartmentResponse updateDepartment(Long id, DepartmentRequest department) {
        DepartmentEntity departmentEntity = departmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Department with id " + id + " not found"));
        departmentEntity.setName(department.name());
        return toResponse(departmentEntity);
    }

    public void  deleteDepartmentById(Long id) {
        if (employeeRepository.existsByDepartment_Id(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete a department that still has employees");
        }
        DepartmentEntity entity = departmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Department with id " + id + " not found"
                ));
        departmentRepository.delete(entity);
    }

    public List<EmployeeResponse> findEmployeesByDepartment(Long id){
        getDepartmentById(id);
        return employeeRepository.findByDepartment_Id(id)
                .stream()
                .map(employee -> employeeService.toResponse(employee))
                .toList();
    }

    public DepartmentResponse toResponse(DepartmentEntity entity){
        return new DepartmentResponse(
                entity.getId(),
                entity.getName()
        );
    }
}
