package cz.muni.fi.pa165.airportservice.application.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportUpdatedEvent;
import cz.muni.fi.pa165.airportservice.domain.model.messaging.OutboxEvent;
import cz.muni.fi.pa165.airportservice.infrastructure.messaging.OutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

@Component
public class AirportEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(AirportEventPublisher.class);
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public AirportEventPublisher(OutboxRepository outboxRepository, ObjectMapper objectMapper) {
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    public void publishAirportCreated(AirportCreatedEvent event) {
        saveOutbox(MessagingQueues.AIRPORT_CREATED_EVENT_QUEUE, event);
    }

    public void publishAirportUpdated(AirportUpdatedEvent event) {
        saveOutbox(MessagingQueues.AIRPORT_UPDATED_EVENT_QUEUE, event);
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
