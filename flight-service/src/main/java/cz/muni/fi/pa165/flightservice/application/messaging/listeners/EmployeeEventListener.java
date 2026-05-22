package cz.muni.fi.pa165.flightservice.application.messaging.listeners;

import cz.muni.fi.pa165.flightservice.application.mapper.FlightEventMapper;
import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.repository.EmployeeRepository;
import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.employee.EmployeeCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.employee.EmployeeUpdatedEvent;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class EmployeeEventListener {
    private final EmployeeRepository employeeRepository;

    public EmployeeEventListener(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @JmsListener(destination = MessagingQueues.EMPLOYEE_CREATED_EVENT_QUEUE)
    @Transactional
    public void handleEmployeeCreated(EmployeeCreatedEvent event) {
        Employee employee = FlightEventMapper.toEmployee(event);
        employeeRepository.create(employee);
    }

    @JmsListener(destination = MessagingQueues.EMPLOYEE_UPDATED_EVENT_QUEUE)
    @Transactional
    public void handleEmployeeUpdated(EmployeeUpdatedEvent event) {
        employeeRepository.getByForeignId(event.id())
                .ifPresent(employee -> {
                    employee.setRole(event.role());
                    employeeRepository.update(employee);
                });
    }
}