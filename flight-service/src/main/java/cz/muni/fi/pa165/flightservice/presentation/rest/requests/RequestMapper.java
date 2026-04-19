package cz.muni.fi.pa165.flightservice.presentation.rest.requests;

import cz.muni.fi.pa165.flightservice.application.dto.FlightCreateDTO;

public class RequestMapper {
    public static FlightCreateDTO toDto(CreateFlightRequest request) {
        return new FlightCreateDTO(
                request.originId(),
                request.destinationId(),
                request.gateCode(),
                request.scheduledDeparture(),
                request.scheduledArrival(),
                request.aircraftId(),
                request.captainId(),
                request.firstOfficerId(),
                request.cabinCrewIds()
        );
    }
}
