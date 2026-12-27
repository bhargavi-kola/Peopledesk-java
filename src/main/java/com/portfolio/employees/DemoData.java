package com.portfolio.employees;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.LocalDate;
import java.util.List;

@Configuration
public class DemoData {
    @Bean
    @ConditionalOnProperty(name = "app.demo-data", havingValue = "true")
    CommandLineRunner seedEmployees(EmployeeRepository repository) {
        return args -> {
            if (repository.count() != 0) return;
            repository.saveAll(List.of(
                new Employee(new EmployeeRequest("Aarav Rao", "aarav@example.test", "Engineering", "Software Engineer", LocalDate.of(2023, 3, 14), EmployeeStatus.ACTIVE)),
                new Employee(new EmployeeRequest("Meera Sen", "meera@example.test", "Finance", "Financial Analyst", LocalDate.of(2024, 1, 10), EmployeeStatus.ACTIVE)),
                new Employee(new EmployeeRequest("Sara Das", "sara@example.test", "People", "HR Specialist", LocalDate.of(2022, 8, 1), EmployeeStatus.ON_LEAVE)),
                new Employee(new EmployeeRequest("Dev Nair", "dev@example.test", "Engineering", "QA Engineer", LocalDate.of(2025, 2, 6), EmployeeStatus.ACTIVE))
            ));
        };
    }
}
