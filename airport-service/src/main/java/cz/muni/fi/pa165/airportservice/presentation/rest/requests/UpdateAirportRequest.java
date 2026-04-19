package cz.muni.fi.pa165.airportservice.presentation.rest.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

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
        @Positive(message = "xCoordinate must be positive")
        int xCoordinate,
        @Positive(message = "yCoordinate must be positive")
        int yCoordinate
) {
}
