package cz.muni.fi.pa165.airportservice.domain.model.messaging;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Entity
@Table(name = "processed_jms_events")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProcessedJmsEvent {
    @Id
    @Column(name = "event_id", length = 36, unique = true)
    private String eventId;
    @Column(name = "processed_at", nullable = false)
    private Instant processedAt;

    public ProcessedJmsEvent(String eventId) {
        this.eventId = eventId;
        this.processedAt = Instant.now();
    }
}
