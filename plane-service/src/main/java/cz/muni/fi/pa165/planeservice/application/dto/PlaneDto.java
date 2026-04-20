package cz.muni.fi.pa165.planeservice.application.dto;

import cz.muni.fi.pa165.planeservice.domain.model.PlaneStatus;

import java.time.Instant;

public record PlaneDto(
        Integer id,
        String registrationCode,
        PlaneModelDto model,
        PlaneStatus status,
        Instant maintenanceUntil
) {
}
