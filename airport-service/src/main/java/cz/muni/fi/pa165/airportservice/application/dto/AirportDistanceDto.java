package cz.muni.fi.pa165.airportservice.application.dto;

public record AirportDistanceDto(
        int fromAirportId,
        int toAirportId,
        double distance
) {
}
