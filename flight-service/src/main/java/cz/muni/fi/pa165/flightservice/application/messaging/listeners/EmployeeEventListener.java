package cz.muni.fi.pa165.flightservice.application.messaging.listeners;

import cz.muni.fi.pa165.flightservice.application.mapper.FlightEventMapper;
import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.repository.EmployeeRepository;
import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.employee.EmployeeCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.employee.EmployeeUpdatedEvent;
import cz.muni.fi.pa165.flightservice.domain.model.messaging.ProcessedJmsEvent;
import cz.muni.fi.pa165.flightservice.infrastructure.messaging.ProcessedJmsEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class EmployeeEventListener {
    private static final Logger log = LoggerFactory.getLogger(EmployeeEventListener.class);
    private final EmployeeRepository employeeRepository;
    private final ProcessedJmsEventRepository processedJmsEventRepository;

    public EmployeeEventListener(EmployeeRepository employeeRepository,
            ProcessedJmsEventRepository processedJmsEventRepository) {
        this.employeeRepository = employeeRepository;
        this.processedJmsEventRepository = processedJmsEventRepository;
    }

    @JmsListener(destination = MessagingQueues.EMPLOYEE_CREATED_EVENT_QUEUE)
    @Transactional
    public void handleEmployeeCreated(EmployeeCreatedEvent event) {
        log.info("Received EmployeeCreatedEvent eventId={} employeeId={}", event.eventId(), event.id());
        try {
            processedJmsEventRepository.save(new ProcessedJmsEvent(event.eventId().toString()));
        } catch (DataIntegrityViolationException e) {
            log.info("Duplicate EmployeeCreatedEvent eventId={} entityId={}, skipped", event.eventId(), event.id());
            return;
        }

        employeeRepository.getByForeignId(event.id()).ifPresentOrElse(
                existing -> {
                    existing.setRole(event.role());
                    employeeRepository.update(existing);
                },
                () -> {
                    Employee employee = FlightEventMapper.toEmployee(event);
                    employeeRepository.create(employee);
                });
        log.info("Processed EmployeeCreatedEvent eventId={} entityId={}", event.eventId(), event.id());
    }

    @JmsListener(destination = MessagingQueues.EMPLOYEE_UPDATED_EVENT_QUEUE)
    @Transactional
    public void handleEmployeeUpdated(EmployeeUpdatedEvent event) {
        log.info("Received EmployeeUpdatedEvent eventId={} employeeId={}", event.eventId(), event.id());
        try {
            processedJmsEventRepository.save(new ProcessedJmsEvent(event.eventId().toString()));
        } catch (DataIntegrityViolationException e) {
            log.info("Duplicate EmployeeUpdatedEvent eventId={} entityId={}, skipped", event.eventId(), event.id());
            return;
        }

        employeeRepository.getByForeignId(event.id())
                .ifPresent(employee -> {
                    employee.setRole(event.role());
                    employeeRepository.update(employee);
                });
        log.info("Processed EmployeeUpdatedEvent eventId={} entityId={}", event.eventId(), event.id());
    }
}
