package cz.muni.fi.pa165.flightservice.application.dto;

import java.time.Instant;
import java.util.List;

public record FlightCreateDTO(
    int originId,
    int destinationId,
    String departureGateCode,
    String arrivalGateCode,
    Instant scheduledDeparture,
    int aircraftId,
    int captainId,
    int coPilotId,
    List<Integer> cabinCrewIds
) {}
