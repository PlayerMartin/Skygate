package cz.muni.fi.pa165.shared.messaging.events.flight;

import cz.muni.fi.pa165.shared.messaging.events.DomainEvent;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record FlightCreatedEvent(
        UUID eventId,
        int id,
        int originId,
        int destinationId,
        String departureGateCode,
        String arrivalGateCode,
        Instant scheduledDeparture,
        Instant scheduledArrival,
        int aircraftId,
        int captainId,
        int coPilotId,
        List<Integer> cabinCrewIds) implements DomainEvent {
}
