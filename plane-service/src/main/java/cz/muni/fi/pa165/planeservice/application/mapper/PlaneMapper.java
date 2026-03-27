package cz.muni.fi.pa165.planeservice.application.mapper;

import cz.muni.fi.pa165.planeservice.application.dto.PlaneDto;
import cz.muni.fi.pa165.planeservice.domain.model.Plane;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneStatus;

import java.util.List;

public final class PlaneMapper {
    private PlaneMapper() {
    }

    public static PlaneDto toDto(Plane plane) {
        return new PlaneDto(
                plane.getId(),
                plane.getName(),
                plane.getManufacturer(),
                plane.getModel(),
                plane.getCapacity(),
                plane.getRangeKm(),
                plane.getSpeedKmh(),
                plane.getStatus().name(),
                plane.getMaintenanceUntil() != null ? plane.getMaintenanceUntil().toString() : null
        );
    }

    public static Plane toDomain(PlaneDto dto) {
        return new Plane(
                dto.id(),
                dto.name(),
                dto.manufacturer(),
                dto.model(),
                dto.capacity(),
                dto.rangeKm(),
                dto.speedKmh(),
                PlaneStatus.valueOf(dto.status()),
                null
        );
    }

    public static List<PlaneDto> toDtoList(List<Plane> planes) {
        return planes.stream()
                .map(PlaneMapper::toDto)
                .toList();
    }
}
