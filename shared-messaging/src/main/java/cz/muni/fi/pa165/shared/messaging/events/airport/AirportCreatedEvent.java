package cz.muni.fi.pa165.shared.messaging.events.airport;

import cz.muni.fi.pa165.shared.messaging.events.DomainEvent;

import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

public record AirportCreatedEvent(
        UUID eventId,
        int id,
        String airportCode,
        String city,
        String country,
        ZoneId zoneId,
        int xCoord,
        int yCoord,
        List<AirportGateEvent> gates) implements DomainEvent {
}
