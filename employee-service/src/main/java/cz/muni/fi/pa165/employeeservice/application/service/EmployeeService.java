package cz.muni.fi.pa165.employeeservice.application.service;

import cz.muni.fi.pa165.employeeservice.application.exceptions.EmployeeNotFoundException;
import cz.muni.fi.pa165.employeeservice.application.mapper.EmployeeEventMapper;
import cz.muni.fi.pa165.employeeservice.application.messaging.EmployeeEventPublisher;
import cz.muni.fi.pa165.employeeservice.application.service.model.AvailabilityCheck;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlotReservation;
import cz.muni.fi.pa165.employeeservice.domain.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static cz.muni.fi.pa165.employeeservice.application.service.ReservationService.findReservationViolation;

@Service
@Transactional(readOnly = true)
public class EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final EmployeeEventPublisher eventPublisher;

    public EmployeeService(EmployeeRepository employeeRepository, EmployeeEventPublisher eventPublisher) {
        this.employeeRepository = employeeRepository;
        this.eventPublisher = eventPublisher;
    }

    public Employee getById(Integer employeeId) {
        return employeeRepository.getById(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId));
    }

    public List<Employee> getAll() {
        return employeeRepository.getAll();
    }

    @Transactional
    public Employee create(Employee employee) {
        Employee createdEmployee = employeeRepository.create(employee);
        eventPublisher.publishEmployeeCreated(EmployeeEventMapper.toCreatedEvent(createdEmployee));
        return createdEmployee;
    }

    @Transactional
    public Employee update(Integer employeeId, Employee employee) {
        getById(employeeId);

        Employee updatedEmployee = new Employee(employeeId, employee.getFirstName(),
                employee.getLastName(), employee.getStatus(), employee.getRole());

        updatedEmployee.replaceLanguages(employee.getLanguages());
        updatedEmployee.replaceQualifications(employee.getQualifications());
        employee.getTimeSlotReservations().forEach(updatedEmployee::addTimeSlotReservation);

        Employee persistedEmployee = employeeRepository.update(employeeId, updatedEmployee);
        eventPublisher.publishEmployeeUpdated(EmployeeEventMapper.toUpdatedEvent(persistedEmployee));
        return persistedEmployee;
    }

    @Transactional
    public void delete(Integer employeeId) {
        boolean deleted = employeeRepository.delete(employeeId);
        if (!deleted) {
            throw new EmployeeNotFoundException(employeeId);
        }
    }

    public AvailabilityCheck checkEmployeeAvailability(Integer employeeId, TimeSlotReservation timeSlotReservation) {
        Objects.requireNonNull(employeeId, "employee must not be null");
        Objects.requireNonNull(timeSlotReservation, "timeSlot must not be null");

        Employee employee = employeeRepository.getById(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId));

        Optional<String> violation = findReservationViolation(employee, timeSlotReservation);

        return new AvailabilityCheck(violation.isEmpty(), violation.orElse(null));
    }
}