package cz.muni.fi.pa165.airportservice.application.dto;

public record UpdateAirportDto(
        Integer id,
        String country,
        String city,
        String airportCode,
        String timeZone,
        int xCoordinate,
        int yCoordinate
) {
}
