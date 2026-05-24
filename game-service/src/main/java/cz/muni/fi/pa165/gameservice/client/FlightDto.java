package cz.muni.fi.pa165.gameservice.client;

import java.time.Instant;

public record FlightDto(
        int id,
        int originId,
        int destinationId,
        int aircraftId,
        int passengerCount,
        Instant scheduledDeparture,
        Instant scheduledArrival,
        Instant actualDeparture,
        Instant actualArrival,
        String status
) {
}
