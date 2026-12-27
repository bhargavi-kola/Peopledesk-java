package com.portfolio.employees;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record EmployeeRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 180) String email,
        @NotBlank @Size(max = 80) String department,
        @NotBlank @Size(max = 100) String jobTitle,
        @NotNull @PastOrPresent LocalDate joiningDate,
        @NotNull EmployeeStatus status) {
}
