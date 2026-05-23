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

    public void publishPlaneCreated(PlaneCreatedEvent event) {
        jmsTemplate.convertAndSend(MessagingQueues.PLANE_CREATED_EVENT_QUEUE, event);
    }

    public void publishPlaneUpdated(PlaneUpdatedEvent event) {
        jmsTemplate.convertAndSend(MessagingQueues.PLANE_UPDATED_EVENT_QUEUE, event);
    }
}