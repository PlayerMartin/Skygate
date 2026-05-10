package cz.muni.fi.pa165.airportservice.presentation.rest.requests;

import jakarta.validation.constraints.NotBlank;

public record CreateAirportRequest(
        @NotBlank(message = "country must not be blank")
        String country,
        @NotBlank(message = "city must not be blank")
        String city,
        @NotBlank(message = "airportCode must not be blank")
        String airportCode,
        @NotBlank(message = "timeZone must not be blank")
        String timeZone,
        int xCoordinate,
        int yCoordinate
) {
}
