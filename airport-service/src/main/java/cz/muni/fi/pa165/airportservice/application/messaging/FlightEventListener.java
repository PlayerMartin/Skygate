package cz.muni.fi.pa165.airportservice.application.messaging;

import cz.muni.fi.pa165.airportservice.application.service.AirportService;
import cz.muni.fi.pa165.shared.enums.flight.FlightStatus;
import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.flight.FlightUpdatedEvent;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class FlightEventListener {
    private final AirportService airportService;

    public FlightEventListener(AirportService airportService) {
        this.airportService = airportService;
    }

    @JmsListener(destination = MessagingQueues.FLIGHT_AIRPORT_EVENTS_QUEUE)
    public void onFlightUpdated(FlightUpdatedEvent event) {
        if (!isDepartureEvent(event)) {
            return;
        }

        airportService.removeWaitingPassengers(event.originId(), Math.max(0, event.passengerCount()));
    }

    private boolean isDepartureEvent(FlightUpdatedEvent event) {
        return event != null && event.status() == FlightStatus.IN_PROGRESS;
    }
}
