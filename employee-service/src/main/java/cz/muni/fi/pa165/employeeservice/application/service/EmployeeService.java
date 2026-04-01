package cz.muni.fi.pa165.employeeservice.application.service;

import cz.muni.fi.pa165.employeeservice.application.exceptions.EmployeeNotFoundException;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlot;
import cz.muni.fi.pa165.employeeservice.domain.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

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
        employee.getUnavailabilitySlots().forEach(updatedEmployee::addUnavailabilitySlot);
        return employeeRepository.update(employeeId, updatedEmployee);
    }

    public void delete(Integer employeeId) {
        boolean deleted = employeeRepository.delete(employeeId);
        if (!deleted) {
            throw new EmployeeNotFoundException(employeeId);
        }
    }
    // TODO: add logic that if timeslot.reason == active
    public Employee addUnavailabilitySlot(Integer employeeId, TimeSlot slot) {
        Employee employee = getById(employeeId);
        employee.addUnavailabilitySlot(slot);
        return employeeRepository.update(employeeId, employee);
    }

}
