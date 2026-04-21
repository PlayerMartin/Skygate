package cz.muni.fi.pa165.flightservice.application.messaging;

import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.AirportCreatedEvent;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

// TODO delete or change -> just for testing and so you know how to listen to events
@Component
public class AirportCreatedTestListener {
    @JmsListener(destination = MessagingQueues.AIRPORT_EVENTS_QUEUE)
    public void onAirportCreated(AirportCreatedEvent event) {
        System.out.println("TEST JMS flight-service received AirportCreatedEvent: " + event);
    }
}
