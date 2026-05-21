package cz.muni.fi.pa165.flightservice.presentation.rest.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;
import java.util.List;

public record CreateFlightRequest(
        @Positive(message = "originId must be positive") int originId,
        @Positive(message = "destinationId must be positive") int destinationId,
        @NotBlank(message = "departureGateCode must not be blank") String departureGateCode,
        @NotBlank(message = "arrivalGateCode must not be blank") String arrivalGateCode,
        @NotNull(message = "scheduledDeparture must not be null") Instant scheduledDeparture,
        @NotNull(message = "scheduledArrival must not be null") Instant scheduledArrival,
        @Positive(message = "aircraftId must be positive") int aircraftId,
        @Positive(message = "captainId must be positive") int captainId,
        @Positive(message = "copilotId must be positive") int copilotId,
        @NotNull(message = "cabinCrewIds must not be null") List<Integer> cabinCrewIds) {
}
