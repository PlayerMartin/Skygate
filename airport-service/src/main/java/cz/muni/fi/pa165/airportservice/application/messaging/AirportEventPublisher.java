package cz.muni.fi.pa165.airportservice.application.messaging;

import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportUpdatedEvent;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class AirportEventPublisher {
    private final JmsTemplate jmsTemplate;

    public AirportEventPublisher(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    public void publishAirportCreatedEvent(AirportCreatedEvent eventPayload) {
        jmsTemplate.convertAndSend(MessagingQueues.AIRPORT_EVENTS_QUEUE, eventPayload);
    }

    public void publishAirportUpdatedEvent(AirportUpdatedEvent eventPayload) {
        jmsTemplate.convertAndSend(MessagingQueues.AIRPORT_EVENTS_QUEUE, eventPayload);
    }
}
