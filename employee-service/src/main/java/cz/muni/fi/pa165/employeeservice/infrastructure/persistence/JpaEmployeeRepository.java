package cz.muni.fi.pa165.employeeservice.infrastructure.persistence;

import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.repository.EmployeeRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class JpaEmployeeRepository implements EmployeeRepository {

    private final EmployeeJpaRepository employeeJpaRepository;

    public JpaEmployeeRepository(EmployeeJpaRepository employeeJpaRepository) {
        this.employeeJpaRepository = employeeJpaRepository;
    }

    @Override
    public Optional<Employee> getById(Integer id) {
        return employeeJpaRepository.findById(id);
    }

    @Override
    public List<Employee> getAll() {
        return employeeJpaRepository.findAllByOrderByIdAsc();
    }

    @Override
    public Employee create(Employee employee) {
        Objects.requireNonNull(employee, "employee must not be null");
        return employeeJpaRepository.save(employee);
    }

    @Override
    public Employee update(Integer id, Employee employee) {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(employee, "employee must not be null");

        if (employee.getId() == null) {
            throw new IllegalArgumentException("Employee id in payload must not be null");
        }

        if (!id.equals(employee.getId())) {
            throw new IllegalArgumentException("Employee id in path and payload must match");
        }

        return employeeJpaRepository.save(employee);
    }

    @Override
    public boolean delete(Integer id) {
        if (!employeeJpaRepository.existsById(id)) {
            return false;
        }

        employeeJpaRepository.deleteById(id);
        return true;
    }
}
