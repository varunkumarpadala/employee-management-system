package com.example.employeemanagement.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmployeeRequest(
    @NotBlank(message = "First Name is required")
    String firstName,

    @NotBlank(message = "Last Name is required")
    String lastName,

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    String email,

    Long departmentId
) {
}
