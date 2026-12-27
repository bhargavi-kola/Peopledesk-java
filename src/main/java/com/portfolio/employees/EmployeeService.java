package com.portfolio.employees;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class EmployeeService {
    private final EmployeeRepository repository;
    public EmployeeService(EmployeeRepository repository) { this.repository = repository; }

    public List<Employee> list(String search, EmployeeStatus status) {
        return repository.findAll((Specification<Employee>) (root, query, cb) -> {
            var predicate = cb.conjunction();
            if (search != null && !search.isBlank()) {
                String text = "%" + search.strip().toLowerCase(Locale.ROOT).replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
                predicate = cb.and(predicate, cb.or(
                        cb.like(cb.lower(root.get("name")), text, '\\'),
                        cb.like(cb.lower(root.get("email")), text, '\\'),
                        cb.like(cb.lower(root.get("department")), text, '\\'),
                        cb.like(cb.lower(root.get("jobTitle")), text, '\\')));
            }
            if (status != null) predicate = cb.and(predicate, cb.equal(root.get("status"), status));
            return predicate;
        }, Sort.by(Sort.Order.asc("name"), Sort.Order.asc("id")));
    }

    public Employee get(long id) {
        return repository.findById(id).orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    @Transactional
    public Employee create(EmployeeRequest request) {
        ensureEmailAvailable(request.email(), null);
        return repository.saveAndFlush(new Employee(request));
    }

    @Transactional
    public Employee update(long id, EmployeeRequest request) {
        Employee existing = get(id);
        ensureEmailAvailable(request.email(), id);
        existing.update(request);
        return repository.saveAndFlush(existing);
    }

    @Transactional
    public void delete(long id) {
        Employee existing = get(id);
        repository.delete(existing);
    }

    private void ensureEmailAvailable(String email, Long allowedId) {
        repository.findByEmail(email.strip().toLowerCase(Locale.ROOT)).ifPresent(employee -> {
            if (!Objects.equals(employee.getId(), allowedId)) throw new DuplicateEmailException();
        });
    }
}
