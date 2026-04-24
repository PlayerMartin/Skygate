package cz.muni.fi.pa165.planeservice.application.facade;

import cz.muni.fi.pa165.planeservice.application.dto.PlaneModelDto;
import cz.muni.fi.pa165.planeservice.application.mapper.PlaneModelMapper;
import cz.muni.fi.pa165.planeservice.application.service.PlaneModelService;
import cz.muni.fi.pa165.planeservice.application.service.PlaneService;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneModel;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PlaneModelFacade {
    private final PlaneModelService planeModelService;
    private final PlaneService planeService;

    public PlaneModelFacade(PlaneModelService planeModelService, PlaneService planeService) {
        this.planeModelService = planeModelService;
        this.planeService = planeService;
    }

    public PlaneModelDto create(PlaneModelDto dto) {
        PlaneModel model = PlaneModelMapper.toDomain(dto);
        return PlaneModelMapper.toDto(planeModelService.create(model));
    }

    public PlaneModelDto update(int id, PlaneModelDto dto) {
        PlaneModel model = PlaneModelMapper.toDomain(dto);
        PlaneModel saved = planeModelService.update(id, model);
        planeService.publishPlaneUpdatedForModel(saved.getId());
        return PlaneModelMapper.toDto(saved);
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
