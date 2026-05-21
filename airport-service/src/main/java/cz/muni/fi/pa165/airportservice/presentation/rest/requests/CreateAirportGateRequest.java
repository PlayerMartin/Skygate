package cz.muni.fi.pa165.airportservice.presentation.rest.requests;

import jakarta.validation.constraints.NotBlank;

public record CreateAirportGateRequest(
        @NotBlank(message = "gateCode must not be blank")
        String gateCode
) {
}
