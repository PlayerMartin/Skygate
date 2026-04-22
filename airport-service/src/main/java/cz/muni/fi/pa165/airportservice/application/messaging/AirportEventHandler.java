package cz.muni.fi.pa165.airportservice.application.messaging;

import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.flight.FlightUpdatedEvent;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class AirportEventHandler {
    @JmsListener(destination = MessagingQueues.FLIGHT_EVENTS_QUEUE)
    public void onFlightUpdated(FlightUpdatedEvent event) {
        System.out.println("Received flight updated event: " + event);
    }

    // TODO read flight created event and reduce waiting passengers count at the
    // flight origin airport
}
