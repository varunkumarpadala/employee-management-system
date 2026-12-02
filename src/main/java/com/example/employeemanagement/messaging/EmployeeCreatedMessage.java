package com.example.employeemanagement.messaging;

public record EmployeeCreatedMessage(
        Long employeeId,
        String email,
        Long departmentId
) {
}
