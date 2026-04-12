package cz.muni.fi.pa165.airportservice.presentation.rest;

public record CreateAirportRequest(
        Integer id,
        String country,
        String city,
        String airportCode,
        String timeZone,
        int xCoordinate,
        int yCoordinate
) {
}
