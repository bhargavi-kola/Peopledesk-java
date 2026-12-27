package com.portfolio.employees;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "employees", uniqueConstraints = @UniqueConstraint(name = "uq_employee_email", columnNames = "email"))
public class Employee {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 180)
    private String email;

    @Column(nullable = false, length = 80)
    private String department;

    @Column(nullable = false, length = 100)
    private String jobTitle;

    @Column(nullable = false)
    private LocalDate joiningDate;

    @Column(nullable = false, length = 15)
    @Enumerated(EnumType.STRING)
    private EmployeeStatus status;

    protected Employee() {}

    public Employee(EmployeeRequest request) {
        update(request);
    }

    public void update(EmployeeRequest request) {
        this.name = request.name().strip();
        this.email = request.email().strip().toLowerCase(java.util.Locale.ROOT);
        this.department = request.department().strip();
        this.jobTitle = request.jobTitle().strip();
        this.joiningDate = request.joiningDate();
        this.status = request.status();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getDepartment() { return department; }
    public String getJobTitle() { return jobTitle; }
    public LocalDate getJoiningDate() { return joiningDate; }
    public EmployeeStatus getStatus() { return status; }
}
