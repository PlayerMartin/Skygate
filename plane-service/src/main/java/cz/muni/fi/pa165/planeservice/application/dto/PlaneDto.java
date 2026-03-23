package cz.muni.fi.pa165.planeservice.application.dto;

public record PlaneDto(
        Integer id,
        String name,
        String manufacturer,
        String model,
        int capacity,
        int rangeKm,
        int speedKmh,
        String status,
        String maintenanceUntil
) {
}
