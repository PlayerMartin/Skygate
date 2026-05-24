package cz.muni.fi.pa165.gameservice.client;

public record AirportDto(
        int id,
        String city,
        String airportCode,
        String timeZone,
        int waitingPassengerCount
) {
}
