package cz.muni.fi.pa165.flightservice.application.dto;

import cz.muni.fi.pa165.shared.enums.flight.FlightStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

@Getter
@AllArgsConstructor
public class FlightDTO {
    private int id;
    private int captainId;
    private int coPilotId;
    private int originId;
    private int destinationId;
    private int aircraftId;
    private int passengerCount;
    private List<Integer> cabinCrewIds;
    private String departureGateCode;
    private String arrivalGateCode;
    private Instant scheduledDeparture;
    private Instant scheduledArrival;
    private Instant actualDeparture;
    private Instant actualArrival;
    private FlightStatus status;
}
