package cz.muni.fi.pa165.planeservice.application.mapper;

import cz.muni.fi.pa165.planeservice.application.dto.PlaneDto;
import cz.muni.fi.pa165.planeservice.domain.model.Plane;

import java.util.List;

public final class PlaneMapper {
    private PlaneMapper() {
    }

    public static PlaneDto toDto(Plane plane) {
        return new PlaneDto(
                plane.getId(),
                plane.getRegistrationCode(),
                PlaneModelMapper.toDto(plane.getModel()),
                plane.getStatus(),
                plane.getMaintenanceUntil()
        );
    }

    public static List<PlaneDto> toDtoList(List<Plane> planes) {
        return planes.stream()
                .map(PlaneMapper::toDto)
                .toList();
    }
}
