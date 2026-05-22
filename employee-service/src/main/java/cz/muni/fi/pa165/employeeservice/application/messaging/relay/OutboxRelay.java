package cz.muni.fi.pa165.employeeservice.application.messaging.relay;

import cz.muni.fi.pa165.employeeservice.domain.model.messaging.OutboxEvent;
import cz.muni.fi.pa165.employeeservice.infrastructure.messaging.OutboxRepository;
import jakarta.jms.TextMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Component
@ConditionalOnProperty(name = "messaging.outbox.enabled", havingValue = "true")
public class OutboxRelay {
    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);
    private final OutboxRepository outboxRepository;
    private final JmsTemplate jmsTemplate;

    public OutboxRelay(OutboxRepository outboxRepository, JmsTemplate jmsTemplate) {
        this.outboxRepository = outboxRepository;
        this.jmsTemplate = jmsTemplate;
    }

    @Scheduled(fixedDelay = 500)
    @Transactional
    public void relay() {
        List<OutboxEvent> unpublished = outboxRepository.findTop20ByPublishedAtIsNullOrderByCreatedAtAsc();
        for (OutboxEvent event : unpublished) {
            try {
                jmsTemplate.send(event.getDestination(), session -> {
                    TextMessage msg = session.createTextMessage(event.getPayload());
                    msg.setStringProperty("_type", event.getType());
                    if (event.getCorrelationId() != null)
                        msg.setStringProperty("correlationId", event.getCorrelationId());
                    return msg;
                });
                event.markPublished();
                outboxRepository.save(event);
                log.info("Sent {} to {} eventId={}", event.getType(), event.getDestination(),
                        event.getCorrelationId() != null ? event.getCorrelationId() : "N/A");
            } catch (Exception e) {
                log.error("Failed to relay outbox event {} to {}", event.getId(), event.getDestination(), e);
            }
        }
    }
}
