package com.example.employeemanagement.requests;

import jakarta.validation.constraints.NotBlank;

public record DepartmentRequest(
        @NotBlank(message = "Department name must not be blank")
        String name
) {
}
