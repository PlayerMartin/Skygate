package cz.muni.fi.pa165.planeservice.application.messaging.listeners;

import cz.muni.fi.pa165.planeservice.application.service.PlaneService;
import cz.muni.fi.pa165.shared.enums.flight.FlightStatus;
import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.flight.FlightUpdatedEvent;
import cz.muni.fi.pa165.planeservice.domain.model.messaging.ProcessedJmsEvent;
import cz.muni.fi.pa165.planeservice.infrastructure.messaging.ProcessedJmsEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class FlightEventListener {
    private static final Logger log = LoggerFactory.getLogger(FlightEventListener.class);
    private final PlaneService planeService;
    private final ProcessedJmsEventRepository processedJmsEventRepository;

    public FlightEventListener(PlaneService planeService, ProcessedJmsEventRepository processedJmsEventRepository) {
        this.planeService = planeService;
        this.processedJmsEventRepository = processedJmsEventRepository;
    }

    @JmsListener(destination = MessagingQueues.FLIGHT_UPDATED_FOR_PLANE_EVENT_QUEUE)
    @Transactional
    public void handleFlightUpdated(FlightUpdatedEvent event) {
        log.info("Received FlightUpdatedEvent eventId={} aircraftId={} status={}", event.eventId(), event.aircraftId(), event.status());
        try {
            processedJmsEventRepository.save(new ProcessedJmsEvent(event.eventId().toString()));
        } catch (DataIntegrityViolationException e) {
            log.info("Duplicate FlightUpdatedEvent eventId={}, skipped", event.eventId());
            return;
        }

        int aircraftId = event.aircraftId();
        FlightStatus status = event.status();

        switch (status) {
            case IN_PROGRESS -> planeService.takeOff(aircraftId);
            case COMPLETED -> planeService.landed(aircraftId);
            case CANCELLED -> planeService.releaseIfInUse(aircraftId);
            default -> {}
        }
        log.info("Processed FlightUpdatedEvent eventId={} status={}", event.eventId(), status);
    }
}
