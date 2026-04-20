package cz.muni.fi.pa165.planeservice.application.facade;

import cz.muni.fi.pa165.planeservice.application.dto.PlaneModelDto;
import cz.muni.fi.pa165.planeservice.application.mapper.PlaneModelMapper;
import cz.muni.fi.pa165.planeservice.application.service.PlaneModelService;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneModel;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PlaneModelFacade {
    private final PlaneModelService planeModelService;

    public PlaneModelFacade(PlaneModelService planeModelService) {
        this.planeModelService = planeModelService;
    }

    public PlaneModelDto create(PlaneModelDto dto) {
        PlaneModel model = PlaneModelMapper.toDomain(dto);
        return PlaneModelMapper.toDto(planeModelService.create(model));
    }

    public PlaneModelDto update(int id, PlaneModelDto dto) {
        PlaneModel model = PlaneModelMapper.toDomain(dto);
        return PlaneModelMapper.toDto(planeModelService.update(id, model));
    }

    public void delete(int id) {
        planeModelService.delete(id);
    }

    public List<PlaneModelDto> getAll() {
        return PlaneModelMapper.toDtoList(planeModelService.getAll());
    }

    public PlaneModelDto getById(int id) {
        return PlaneModelMapper.toDto(planeModelService.getById(id));
    }

    public List<PlaneModelDto> findByManufacturer(String manufacturer) {
        return PlaneModelMapper.toDtoList(planeModelService.findByManufacturer(manufacturer));
    }
}
