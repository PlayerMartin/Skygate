package cz.muni.fi.pa165.planeservice.application.dto;

public record PlaneModelDto(
        Integer id,
        String manufacturer,
        String name,
        int capacity,
        int rangeKm,
        int speedKmh
) {
}
