package cz.muni.fi.pa165.employeeservice.application.service;

import cz.muni.fi.pa165.employeeservice.application.exceptions.EmployeeNotFoundException;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlotReservation;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Reason;
import cz.muni.fi.pa165.employeeservice.domain.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 *
 * @author Vladimir Borek
 */
@Service
public class EmployeeService {
    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public Employee getById(Integer employeeId) {
        return employeeRepository.getById(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId));
    }

    public List<Employee> getAll() {
        return employeeRepository.getAll();
    }

    public Employee create(Employee employee) {
        return employeeRepository.create(employee);
    }

    public Employee update(Integer employeeId, Employee employee) {
        getById(employeeId); // checks if employee id is present and if not throws exception

        Employee updatedEmployee = new Employee(employeeId, employee.getFirstName(),
                employee.getLastName(), employee.getStatus(), employee.getRole());

        updatedEmployee.replaceLanguages(employee.getLanguages());
        updatedEmployee.replaceQualifications(employee.getQualifications());
        employee.getTimeSlotReservations().forEach(updatedEmployee::addTimeSlotReservation);
        return employeeRepository.update(employeeId, updatedEmployee);
    }

    public void delete(Integer employeeId) {
        boolean deleted = employeeRepository.delete(employeeId);
        if (!deleted) {
            throw new EmployeeNotFoundException(employeeId);
        }
    }
}
