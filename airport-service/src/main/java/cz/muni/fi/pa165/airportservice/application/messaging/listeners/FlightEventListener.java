package cz.muni.fi.pa165.airportservice.application.messaging.listeners;

import cz.muni.fi.pa165.airportservice.application.service.AirportService;
import cz.muni.fi.pa165.shared.enums.flight.FlightStatus;
import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.flight.FlightUpdatedEvent;
import cz.muni.fi.pa165.airportservice.domain.model.messaging.ProcessedJmsEvent;
import cz.muni.fi.pa165.airportservice.infrastructure.messaging.ProcessedJmsEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class FlightEventListener {
    private static final Logger log = LoggerFactory.getLogger(FlightEventListener.class);
    private final AirportService airportService;
    private final ProcessedJmsEventRepository processedJmsEventRepository;

    public FlightEventListener(AirportService airportService, ProcessedJmsEventRepository processedJmsEventRepository) {
        this.airportService = airportService;
        this.processedJmsEventRepository = processedJmsEventRepository;
    }

    @JmsListener(destination = MessagingQueues.FLIGHT_UPDATED_FOR_AIRPORT_EVENT_QUEUE)
    @Transactional
    public void handleFlightUpdated(FlightUpdatedEvent event) {
        log.info("Received FlightUpdatedEvent eventId={} entityId={} status={}", event.eventId(), event.id(),
                event.status());
        try {
            processedJmsEventRepository.save(new ProcessedJmsEvent(event.eventId().toString()));
        } catch (DataIntegrityViolationException e) {
            log.info("Duplicate FlightUpdatedEvent eventId={} entityId={}, skipped", event.eventId(), event.id());
            return;
        }

        if (!isDepartureEvent(event)) {
            return;
        }

        airportService.removeWaitingPassengers(event.originId(), Math.max(0, event.passengerCount()));
        log.info("Processed FlightUpdatedEvent eventId={} entityId={} originId={} passengers={}", event.eventId(),
                event.id(), event.originId(),
                event.passengerCount());
    }

    private boolean isDepartureEvent(FlightUpdatedEvent event) {
        return event != null && event.status() == FlightStatus.IN_PROGRESS;
    }
}
