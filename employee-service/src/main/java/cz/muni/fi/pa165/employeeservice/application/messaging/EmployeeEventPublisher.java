package cz.muni.fi.pa165.employeeservice.application.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.DomainEvent;
import cz.muni.fi.pa165.shared.messaging.events.employee.EmployeeCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.employee.EmployeeUpdatedEvent;
import cz.muni.fi.pa165.employeeservice.domain.model.messaging.OutboxEvent;
import cz.muni.fi.pa165.employeeservice.infrastructure.messaging.OutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class EmployeeEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(EmployeeEventPublisher.class);
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public EmployeeEventPublisher(OutboxRepository outboxRepository, ObjectMapper objectMapper) {
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    public void publishEmployeeCreated(EmployeeCreatedEvent event) {
        saveOutbox(MessagingQueues.EMPLOYEE_CREATED_EVENT_QUEUE, event);
    }

    public void publishEmployeeUpdated(EmployeeUpdatedEvent event) {
        saveOutbox(MessagingQueues.EMPLOYEE_UPDATED_EVENT_QUEUE, event);
    }

    private void saveOutbox(String destination, DomainEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            outboxRepository.save(new OutboxEvent(
                    destination, payload, event.getClass().getName()));
            log.info("Enqueued {} to {} for outbox eventId={}", event.getClass().getSimpleName(), destination,
                    event.eventId());
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize {} for outbox eventId={}", event.getClass().getSimpleName(), event.eventId(),
                    e);
            throw new RuntimeException("Failed to serialize event for outbox", e);
        }
    }
}
