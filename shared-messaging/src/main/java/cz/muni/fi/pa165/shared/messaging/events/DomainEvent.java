package cz.muni.fi.pa165.shared.messaging.events;

import java.util.UUID;

public interface DomainEvent {
    UUID eventId();
}
