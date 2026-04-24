package cz.muni.fi.pa165.planeservice.application.messaging;

import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.plane.PlaneCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.plane.PlaneUpdatedEvent;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class PlaneEventPublisher {
    private final JmsTemplate jmsTemplate;

    public PlaneEventPublisher(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    public void publishCreated(PlaneCreatedEvent event) {
        jmsTemplate.convertAndSend(MessagingQueues.PLANE_EVENTS_QUEUE, event);
    }

    public void publishUpdated(PlaneUpdatedEvent event) {
        jmsTemplate.convertAndSend(MessagingQueues.PLANE_EVENTS_QUEUE, event);
    }
}
