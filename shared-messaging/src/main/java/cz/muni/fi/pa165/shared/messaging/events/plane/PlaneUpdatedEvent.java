package cz.muni.fi.pa165.shared.messaging.events.plane;

import cz.muni.fi.pa165.shared.messaging.events.DomainEvent;

public record PlaneUpdatedEvent(
        int id,
        String registrationCode,
        String modelName,
        int capacity,
        int speed
) implements DomainEvent {
}
