package cz.muni.fi.pa165.flightservice.application.dto;

import java.time.Instant;
import java.util.List;

public record FlightCreateDTO(
    int originId,
    int destinationId,
    String gateCode,
    Instant scheduledDeparture,
    Instant scheduledArrival,
    int aircraftId,
    int captainId,
    int coPilotId,
    List<Integer> cabinCrewIds
) {}