package cz.muni.fi.pa165.flightservice.application.dto;

import cz.muni.fi.pa165.flightservice.domain.utils.FlightStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.List;

@Getter
@AllArgsConstructor
public class FlightDTO {
    private int id;
    private int originId;
    private String originCode;
    private int destinationId;
    private String destinationCode;
    private String gateCode;
    private Instant scheduledDeparture;
    private Instant scheduledArrival;
    private List<Integer> crewIds;
    private Instant actualDeparture;
    private Instant actualArrival;
    private ZonedDateTime localActualArrival;
    private FlightStatus status;
    private int aircraftId;
}