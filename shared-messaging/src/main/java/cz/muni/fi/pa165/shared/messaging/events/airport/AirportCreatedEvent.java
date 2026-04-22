package cz.muni.fi.pa165.shared.messaging.events.airport;

import cz.muni.fi.pa165.shared.messaging.events.DomainEvent;

public record AirportCreatedEvent(
        Integer airportId,
        String airportCode,
        String city,
        String country
) implements DomainEvent {
}
