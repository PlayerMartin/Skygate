package cz.muni.fi.pa165.planeservice.presentation.rest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record PlaneModelRequest(
        @NotBlank(message = "manufacturer must not be blank")
        String manufacturer,
        @NotBlank(message = "name must not be blank")
        String name,
        @Positive(message = "capacity must be positive")
        int capacity,
        @Positive(message = "rangeKm must be positive")
        int rangeKm,
        @Positive(message = "speedKmh must be positive")
        int speedKmh
) {
}
