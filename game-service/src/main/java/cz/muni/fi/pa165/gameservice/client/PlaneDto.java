package cz.muni.fi.pa165.gameservice.client;

import java.time.Instant;

public record PlaneDto(
        int id,
        String registrationCode,
        PlaneModelDto model,
        String status,
        Instant maintenanceUntil
) {
    public record PlaneModelDto(
            int id,
            String manufacturer,
            String name,
            int capacity
    ) {
    }
}
