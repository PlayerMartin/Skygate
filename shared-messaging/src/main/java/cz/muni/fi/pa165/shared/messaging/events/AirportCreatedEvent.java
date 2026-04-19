package cz.muni.fi.pa165.shared.messaging.events;

public record AirportCreatedEvent(
        Integer airportId,
        String airportCode,
        String city,
        String country
) implements DomainEvent {
}
