package com.portfolio.employees;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException() { super("That email address is already in use."); }
}
