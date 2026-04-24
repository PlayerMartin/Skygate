package cz.muni.fi.pa165.flightservice.infrastructure.employee;

import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DefaultEmployeeRepository implements EmployeeRepository {
    private final EmployeeJpaRepository employeeJpaRepository;

    @Autowired
    public DefaultEmployeeRepository(EmployeeJpaRepository employeeJpaRepository) {
        this.employeeJpaRepository = employeeJpaRepository;
    }

    @Override
    public List<Employee> get() {
        return employeeJpaRepository.get();
    }

    @Override
    public Optional<Employee> getByForeignId(int id) {
        return employeeJpaRepository.getByForeignId(id);
    }

    @Override
    public Optional<Employee> create(Employee employee) {
        if (employee == null) {
            return Optional.empty();
        }
        return Optional.of(employeeJpaRepository.create(employee));
    }

    @Override
    public Optional<Employee> update(Employee employee) {
        if (employee == null) {
            return Optional.empty();
        }
        return Optional.of(employeeJpaRepository.update(employee));
    }

    @Override
    public boolean delete(int id) {
        return employeeJpaRepository.delete(id);
    }
}
