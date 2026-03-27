package cz.muni.fi.pa165.flightservice.application.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class FlightCreateDTO {
    private int originId;
    private int destinationId;
    private String gateCode;
    private Instant scheduledDeparture;
    private Instant scheduledArrival;
    private int aircraftId;
}