package cz.muni.fi.pa165.planeservice.application.dto;

public record PlaneRangeCheckDto(
        int planeId,
        int distanceKm,
        int rangeKm,
        boolean canReach
) {
}
