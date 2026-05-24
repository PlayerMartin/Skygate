package cz.muni.fi.pa165.shared.messaging.events.plane;

import cz.muni.fi.pa165.shared.messaging.events.DomainEvent;

import java.util.UUID;

public record PlaneUpdatedEvent(
        UUID eventId,
        int id,
        String modelName,
        int capacity,
        int rangeKm,
        int speed) implements DomainEvent {
}
