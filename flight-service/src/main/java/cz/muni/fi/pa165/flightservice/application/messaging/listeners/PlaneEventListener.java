package cz.muni.fi.pa165.flightservice.application.messaging.listeners;

import cz.muni.fi.pa165.flightservice.application.mapper.FlightEventMapper;
import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import cz.muni.fi.pa165.flightservice.domain.repository.AircraftRepository;
import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.plane.PlaneCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.plane.PlaneUpdatedEvent;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PlaneEventListener {
    private final AircraftRepository aircraftRepository;

    public PlaneEventListener(AircraftRepository aircraftRepository) {
        this.aircraftRepository = aircraftRepository;
    }

    @JmsListener(destination = MessagingQueues.PLANE_CREATED_EVENT_QUEUE)
    @Transactional
    public void handlePlaneCreated(PlaneCreatedEvent event) {
        Aircraft aircraft = FlightEventMapper.toAircraft(event);
        aircraftRepository.create(aircraft);
    }

    @JmsListener(destination = MessagingQueues.PLANE_UPDATED_EVENT_QUEUE)
    @Transactional
    public void handlePlaneUpdated(PlaneUpdatedEvent event) {
        aircraftRepository.getByForeignId(event.id()).ifPresent(aircraft -> {
            aircraft.setCapacity(event.capacity());
            aircraft.setRangeKm(event.rangeKm());
            aircraft.setSpeed(event.speed());
            aircraftRepository.update(aircraft);
        });
    }
}