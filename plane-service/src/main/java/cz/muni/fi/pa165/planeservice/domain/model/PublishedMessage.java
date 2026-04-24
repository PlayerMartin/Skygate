package cz.muni.fi.pa165.planeservice.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "published_messages")
public class PublishedMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String queue;

    @Column(nullable = false)
    private String eventType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(nullable = false)
    private Instant publishedAt;

    protected PublishedMessage() {
    }

    public PublishedMessage(String queue, String eventType, String payload, Instant publishedAt) {
        this.queue = queue;
        this.eventType = eventType;
        this.payload = payload;
        this.publishedAt = publishedAt;
    }

    public Integer getId() {
        return id;
    }

    public String getQueue() {
        return queue;
    }

    public String getEventType() {
        return eventType;
    }

    public String getPayload() {
        return payload;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }
}
