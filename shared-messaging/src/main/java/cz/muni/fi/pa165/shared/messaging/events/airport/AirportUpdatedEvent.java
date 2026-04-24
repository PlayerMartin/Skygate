package cz.muni.fi.pa165.shared.messaging.events.airport;

import cz.muni.fi.pa165.shared.messaging.events.DomainEvent;

import java.time.ZoneId;

public record AirportUpdatedEvent(
        int id,
        String airportCode,
        String city,
        String country,
        ZoneId zoneId,
        int xCoord,
        int yCoord
) implements DomainEvent {
}
