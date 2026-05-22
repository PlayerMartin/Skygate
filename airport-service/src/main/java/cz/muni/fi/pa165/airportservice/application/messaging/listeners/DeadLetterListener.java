package cz.muni.fi.pa165.airportservice.application.messaging.listeners;

import jakarta.jms.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "messaging.dlq.enabled", havingValue = "true")
public class DeadLetterListener {
    private static final Logger log = LoggerFactory.getLogger(DeadLetterListener.class);

    @JmsListener(destination = "DLQ.airport-service")
    public void handleDeadLetter(Message message) {
        try {
            String originalDestination = message.getStringProperty("_AMQ_ORIGINAL_DESTINATION");
            String messageId = message.getJMSMessageID();
            String correlationId = message.getStringProperty("correlationId");
            String body = message.getBody(String.class);
            log.warn("Dead letter received | originalDestination={} | messageId={} | correlationId={} | body={}",
                    originalDestination, messageId, correlationId, body);
        } catch (Exception e) {
            log.error("Failed to process dead letter message", e);
        }
    }
}
