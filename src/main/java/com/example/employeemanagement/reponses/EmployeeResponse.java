package com.example.employeemanagement.reponses;

public record EmployeeResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        Long departmentId,
        String departmentName
) {
}
