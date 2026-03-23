package cz.muni.fi.pa165.planeservice.presentation.rest;

public record PlaneRequest(
        Integer id,
        String name,
        String manufacturer,
        String model,
        int capacity,
        int rangeKm,
        int speedKmh
) {
}
