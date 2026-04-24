package cz.muni.fi.pa165.flightservice.domain.repository;

import cz.muni.fi.pa165.flightservice.domain.model.Employee;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository {
    List<Employee> get();

    Optional<Employee> getByForeignId(int id);

    Optional<Employee> create(Employee employee);

    Optional<Employee> update(Employee employee);

    boolean delete(int id);
}
