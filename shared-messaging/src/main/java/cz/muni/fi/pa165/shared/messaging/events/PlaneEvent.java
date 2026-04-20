package cz.muni.fi.pa165.shared.messaging.events;

public record PlaneEvent(
        EventType eventType,
        Integer planeId,
        String registrationCode,
        Integer modelId
) implements DomainEvent {

    public enum EventType {
        CREATED,
        UPDATED
    }
}
