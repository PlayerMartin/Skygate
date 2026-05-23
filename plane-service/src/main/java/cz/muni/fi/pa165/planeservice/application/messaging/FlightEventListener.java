package cz.muni.fi.pa165.planeservice.application.messaging;

import cz.muni.fi.pa165.planeservice.application.service.PlaneService;
import cz.muni.fi.pa165.shared.enums.flight.FlightStatus;
import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.flight.FlightUpdatedEvent;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class FlightEventListener {
    private final PlaneService planeService;

    public FlightEventListener(PlaneService planeService) {
        this.planeService = planeService;
    }

    @JmsListener(destination = MessagingQueues.FLIGHT_UPDATED_FOR_PLANE_EVENT_QUEUE)
    @Transactional
    public void handleFlightUpdated(FlightUpdatedEvent event) {
        int aircraftId = event.aircraftId();
        FlightStatus status = event.status();

        switch (status) {
            case IN_PROGRESS -> planeService.takeOff(aircraftId);
            case COMPLETED -> planeService.landed(aircraftId);
            case CANCELLED -> planeService.releaseIfInUse(aircraftId);
            default -> {
            }
        }
    }
}