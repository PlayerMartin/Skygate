package cz.muni.fi.pa165.flightservice.application.messaging.listeners;

import cz.muni.fi.pa165.flightservice.application.mapper.FlightEventMapper;
import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import cz.muni.fi.pa165.flightservice.domain.repository.AircraftRepository;
import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.plane.PlaneCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.plane.PlaneUpdatedEvent;
import cz.muni.fi.pa165.flightservice.domain.model.messaging.ProcessedJmsEvent;
import cz.muni.fi.pa165.flightservice.infrastructure.messaging.ProcessedJmsEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PlaneEventListener {
    private static final Logger log = LoggerFactory.getLogger(PlaneEventListener.class);
    private final AircraftRepository aircraftRepository;
    private final ProcessedJmsEventRepository processedJmsEventRepository;

    public PlaneEventListener(AircraftRepository aircraftRepository,
            ProcessedJmsEventRepository processedJmsEventRepository) {
        this.aircraftRepository = aircraftRepository;
        this.processedJmsEventRepository = processedJmsEventRepository;
    }

    @JmsListener(destination = MessagingQueues.PLANE_CREATED_EVENT_QUEUE)
    @Transactional
    public void handlePlaneCreated(PlaneCreatedEvent event) {
        log.info("Received PlaneCreatedEvent eventId={} planeId={}", event.eventId(), event.id());
        try {
            processedJmsEventRepository.save(new ProcessedJmsEvent(event.eventId().toString()));
        } catch (DataIntegrityViolationException e) {
            log.info("Duplicate PlaneCreatedEvent eventId={} entityId={}, skipped", event.eventId(), event.id());
            return;
        }

        aircraftRepository.getByForeignId(event.id()).ifPresentOrElse(
                existing -> {
                    existing.setCapacity(event.capacity());
                    existing.setRangeKm(event.rangeKm());
                    existing.setSpeed(event.speed());
                    aircraftRepository.update(existing);
                },
                () -> {
                    Aircraft aircraft = FlightEventMapper.toAircraft(event);
                    aircraftRepository.create(aircraft);
                });
        log.info("Processed PlaneCreatedEvent eventId={} entityId={}", event.eventId(), event.id());
    }

    @JmsListener(destination = MessagingQueues.PLANE_UPDATED_EVENT_QUEUE)
    @Transactional
    public void handlePlaneUpdated(PlaneUpdatedEvent event) {
        log.info("Received PlaneUpdatedEvent eventId={} planeId={}", event.eventId(), event.id());
        try {
            processedJmsEventRepository.save(new ProcessedJmsEvent(event.eventId().toString()));
        } catch (DataIntegrityViolationException e) {
            log.info("Duplicate PlaneUpdatedEvent eventId={} entityId={}, skipped", event.eventId(), event.id());
            return;
        }

        aircraftRepository.getByForeignId(event.id()).ifPresent(aircraft -> {
            aircraft.setCapacity(event.capacity());
            aircraft.setRangeKm(event.rangeKm());
            aircraft.setSpeed(event.speed());
            aircraftRepository.update(aircraft);
        });
        log.info("Processed PlaneUpdatedEvent eventId={} entityId={}", event.eventId(), event.id());
    }
}
