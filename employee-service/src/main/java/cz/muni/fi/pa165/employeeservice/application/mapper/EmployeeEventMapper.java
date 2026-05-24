package cz.muni.fi.pa165.employeeservice.application.mapper;

import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.shared.messaging.events.employee.EmployeeCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.employee.EmployeeUpdatedEvent;

import java.util.Objects;
import java.util.UUID;

public final class EmployeeEventMapper {
    private EmployeeEventMapper() {
    }

    public static EmployeeCreatedEvent toCreatedEvent(Employee employee) {
        Objects.requireNonNull(employee, "employee must not be null");

        return new EmployeeCreatedEvent(
                UUID.randomUUID(),
                Objects.requireNonNull(employee.getId(), "employee id must not be null"),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getRole());
    }

    public static EmployeeUpdatedEvent toUpdatedEvent(Employee employee) {
        Objects.requireNonNull(employee, "employee must not be null");

        return new EmployeeUpdatedEvent(
                UUID.randomUUID(),
                Objects.requireNonNull(employee.getId(), "employee id must not be null"),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getRole());
    }
}
