package cz.muni.fi.pa165.shared.messaging.events.plane;

import cz.muni.fi.pa165.shared.messaging.events.DomainEvent;

public record PlaneCreatedEvent(
        int id,
        String registrationCode,
        String modelName,
        int capacity,
        int rangeKm,
        int speed
) implements DomainEvent {
}
