package cz.muni.fi.pa165.planeservice.application.dto;

public record PlaneLandedDto(
        int planeId,
        String status,
        boolean maintenanceTriggered,
        String maintenanceUntil
) {
}
