package cz.muni.fi.pa165.planeservice.application.mapper;

import cz.muni.fi.pa165.planeservice.application.dto.PlaneModelDto;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneModel;

import java.util.List;

public final class PlaneModelMapper {
    private PlaneModelMapper() {
    }

    public static PlaneModelDto toDto(PlaneModel model) {
        return new PlaneModelDto(
                model.getId(),
                model.getManufacturer(),
                model.getName(),
                model.getCapacity(),
                model.getRangeKm(),
                model.getSpeedKmh()
        );
    }

    public static PlaneModel toDomain(PlaneModelDto dto) {
        return new PlaneModel(
                dto.id(),
                dto.manufacturer(),
                dto.name(),
                dto.capacity(),
                dto.rangeKm(),
                dto.speedKmh()
        );
    }

    public static List<PlaneModelDto> toDtoList(List<PlaneModel> models) {
        return models.stream()
                .map(PlaneModelMapper::toDto)
                .toList();
    }
}
