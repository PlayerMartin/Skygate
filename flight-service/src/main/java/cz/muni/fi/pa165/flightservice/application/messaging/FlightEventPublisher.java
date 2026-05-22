package cz.muni.fi.pa165.flightservice.application.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.flight.FlightCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.flight.FlightUpdatedEvent;
import cz.muni.fi.pa165.flightservice.domain.model.messaging.OutboxEvent;
import cz.muni.fi.pa165.flightservice.infrastructure.messaging.OutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

@Component
public class FlightEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(FlightEventPublisher.class);
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public FlightEventPublisher(OutboxRepository outboxRepository, ObjectMapper objectMapper) {
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    public void publishFlightCreated(FlightCreatedEvent event) {
        saveOutbox(MessagingQueues.FLIGHT_CREATED_EVENT_QUEUE, event);
    }

    public void publishFlightUpdated(FlightUpdatedEvent event) {
        saveOutbox(MessagingQueues.FLIGHT_UPDATED_FOR_AIRPORT_EVENT_QUEUE, event);
        saveOutbox(MessagingQueues.FLIGHT_UPDATED_FOR_PLANE_EVENT_QUEUE, event);
    }

    private void saveOutbox(String destination, Object event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            outboxRepository.save(new OutboxEvent(
                    destination, payload, event.getClass().getName(), MDC.get("correlationId")));
            log.info("Enqueued {} to {} for outbox", event.getClass().getSimpleName(), destination);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize {} for outbox", event.getClass().getSimpleName(), e);
            throw new RuntimeException("Failed to serialize event for outbox", e);
        }
    }
}
