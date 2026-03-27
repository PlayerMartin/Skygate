package cz.muni.fi.pa165.airportservice.application.dto;

public record AirportLocalTimeDto(
        int airportId,
        String airportCode,
        String timeZone,
        String localTime
) {
}
