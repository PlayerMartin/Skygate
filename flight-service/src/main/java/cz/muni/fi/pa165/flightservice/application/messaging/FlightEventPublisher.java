package cz.muni.fi.pa165.flightservice.application.messaging;

import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.flight.FlightCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.flight.FlightUpdatedEvent;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class FlightEventPublisher {
    private final JmsTemplate jmsTemplate;

    public FlightEventPublisher(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    public void flightCreated(FlightCreatedEvent payload) {
        publishToConsumers(payload);
    }

    public void flightUpdated(FlightUpdatedEvent payload) {
        publishToConsumers(payload);
    }

    private void publishToConsumers(Object payload) {
        jmsTemplate.convertAndSend(MessagingQueues.FLIGHT_AIRPORT_EVENTS_QUEUE, payload);
        jmsTemplate.convertAndSend(MessagingQueues.FLIGHT_PLANE_EVENTS_QUEUE, payload);
    }
}
