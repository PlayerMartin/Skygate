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

    public void publishFlightCreated(FlightCreatedEvent event) {
        jmsTemplate.convertAndSend(MessagingQueues.FLIGHT_CREATED_EVENT_QUEUE, event);
    }

    public void publishFlightUpdated(FlightUpdatedEvent event) {
        jmsTemplate.convertAndSend(MessagingQueues.FLIGHT_UPDATED_FOR_AIRPORT_EVENT_QUEUE, event);
        jmsTemplate.convertAndSend(MessagingQueues.FLIGHT_UPDATED_FOR_PLANE_EVENT_QUEUE, event);
    }
}