package cz.muni.fi.pa165.flightservice.application.messaging.listeners;

import cz.muni.fi.pa165.flightservice.application.mapper.FlightEventMapper;
import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import cz.muni.fi.pa165.flightservice.domain.repository.AircraftRepository;
import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.plane.PlaneCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.plane.PlaneUpdatedEvent;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class PlaneListener {
    private final AircraftRepository aircraftRepository;

    public PlaneListener(AircraftRepository aircraftRepository) {
        this.aircraftRepository = aircraftRepository;
    }

    @JmsListener(destination = MessagingQueues.PLANE_EVENTS_QUEUE)
    public void onAircraftCreated(PlaneCreatedEvent event) {
        Aircraft aircraft = FlightEventMapper.toAircraft(event);
        aircraftRepository.create(aircraft);
    }

    @JmsListener(destination = MessagingQueues.PLANE_EVENTS_QUEUE)
    public void onAircraftUpdated(PlaneUpdatedEvent event) {
        aircraftRepository.get(event.id()).ifPresent(aircraft -> {
            aircraft.setModel(event.modelName());
            aircraft.setTotalSeats(event.capacity());
            aircraftRepository.update(aircraft);
        });
    }
}
