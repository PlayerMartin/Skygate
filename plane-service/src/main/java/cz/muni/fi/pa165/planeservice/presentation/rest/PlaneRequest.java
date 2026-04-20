package cz.muni.fi.pa165.planeservice.presentation.rest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PlaneRequest(
        @NotBlank(message = "registrationCode must not be blank")
        String registrationCode,
        @NotNull(message = "modelId must not be null")
        @Positive(message = "modelId must be positive")
        Integer modelId
) {
}
