package cz.muni.fi.pa165.planeservice.application.dto;

import cz.muni.fi.pa165.planeservice.domain.model.PlaneStatus;

import java.time.Instant;

public record PlaneLandedDto(
        int planeId,
        PlaneStatus status,
        boolean maintenanceTriggered,
        Instant maintenanceUntil
) {
}
