package cz.muni.fi.pa165.planeservice.application.messaging;

import cz.muni.fi.pa165.planeservice.application.service.PlaneService;
import cz.muni.fi.pa165.shared.enums.flight.FlightStatus;
import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.flight.FlightUpdatedEvent;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class PlaneEventHandler {
    private final PlaneService planeService;

    public PlaneEventHandler(PlaneService planeService) {
        this.planeService = planeService;
    }

    @JmsListener(destination = MessagingQueues.FLIGHT_PLANE_EVENTS_QUEUE)
    public void onFlightUpdated(FlightUpdatedEvent event) {
        int aircraftId = event.aircraftId();
        FlightStatus status = event.status();

        switch (status) {
            case IN_PROGRESS -> {
                planeService.takeOff(aircraftId);
            }
            case COMPLETED -> {
                planeService.landed(aircraftId);
            }
            case CANCELLED -> {
                planeService.releaseIfInUse(aircraftId);
            }
            default -> {
                // do nothing
            }
        }
    }
}
