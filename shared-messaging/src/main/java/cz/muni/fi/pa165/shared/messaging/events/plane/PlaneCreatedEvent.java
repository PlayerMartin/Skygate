package cz.muni.fi.pa165.shared.messaging.events.plane;

import cz.muni.fi.pa165.shared.messaging.events.DomainEvent;

public record PlaneCreatedEvent(
        Integer planeId,
        String registrationCode,
        Integer modelId,
        String model,
        Integer capacity) implements DomainEvent {
}
