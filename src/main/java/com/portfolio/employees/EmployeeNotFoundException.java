package com.portfolio.employees;

public class EmployeeNotFoundException extends RuntimeException {
    public EmployeeNotFoundException(long id) { super("Employee " + id + " was not found."); }
}
