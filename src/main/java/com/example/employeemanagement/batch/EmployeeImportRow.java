package com.example.employeemanagement.batch;

public record EmployeeImportRow(
        String firstName,
        String lastName,
        String email,
        Long departmentId
) {
}
