package cz.muni.fi.pa165.airportservice.presentation.rest.requests;

import cz.muni.fi.pa165.airportservice.application.dto.CreateAirportDto;
import cz.muni.fi.pa165.airportservice.application.dto.CreateAirportGateDto;
import cz.muni.fi.pa165.airportservice.application.dto.UpdateAirportDto;

public class RequestMapper {
    public static CreateAirportDto toDto(CreateAirportRequest request) {
        return new CreateAirportDto(
                request.country(),
                request.city(),
                request.airportCode(),
                request.timeZone(),
                request.xCoordinate(),
                request.yCoordinate()
        );
    }

    public static UpdateAirportDto toDto(UpdateAirportRequest request) {
        return new UpdateAirportDto(
                request.id(),
                request.country(),
                request.city(),
                request.airportCode(),
                request.timeZone(),
                request.xCoordinate(),
                request.yCoordinate()
        );
    }

    public static CreateAirportGateDto toDto(CreateAirportGateRequest request) {
        return new CreateAirportGateDto(request.gateCode());
    }
}
