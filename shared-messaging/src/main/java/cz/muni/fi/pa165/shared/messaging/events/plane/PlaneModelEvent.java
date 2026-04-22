package cz.muni.fi.pa165.shared.messaging.events.plane;

import cz.muni.fi.pa165.shared.messaging.events.DomainEvent;

public record PlaneModelEvent(
        EventType eventType,
        Integer modelId,
        String manufacturer,
        String name,
        int capacity,
        int rangeKm,
        int speedKmh
) implements DomainEvent {

    public enum EventType {
        CREATED,
        UPDATED
    }
}
