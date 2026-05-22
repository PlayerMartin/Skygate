package cz.muni.fi.pa165.employeeservice.application.messaging;

import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.employee.EmployeeCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.employee.EmployeeUpdatedEvent;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class EmployeeEventPublisher {
    private final JmsTemplate jmsTemplate;

    public EmployeeEventPublisher(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    public void publishEmployeeCreated(EmployeeCreatedEvent event) {
        jmsTemplate.convertAndSend(MessagingQueues.EMPLOYEE_CREATED_EVENT_QUEUE, event);
    }

    public void publishEmployeeUpdated(EmployeeUpdatedEvent event) {
        jmsTemplate.convertAndSend(MessagingQueues.EMPLOYEE_UPDATED_EVENT_QUEUE, event);
    }
}