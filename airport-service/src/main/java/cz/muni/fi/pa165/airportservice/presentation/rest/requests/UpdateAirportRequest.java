package cz.muni.fi.pa165.airportservice.presentation.rest.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateAirportRequest(
        @NotNull(message = "id must not be null")
        Integer id,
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
