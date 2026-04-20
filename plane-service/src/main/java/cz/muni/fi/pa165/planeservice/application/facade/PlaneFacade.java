package cz.muni.fi.pa165.planeservice.application.facade;

import cz.muni.fi.pa165.planeservice.application.dto.PlaneDto;
import cz.muni.fi.pa165.planeservice.application.dto.PlaneLandedDto;
import cz.muni.fi.pa165.planeservice.application.dto.PlaneRangeCheckDto;
import cz.muni.fi.pa165.planeservice.application.mapper.PlaneMapper;
import cz.muni.fi.pa165.planeservice.application.service.PlaneModelService;
import cz.muni.fi.pa165.planeservice.application.service.PlaneService;
import cz.muni.fi.pa165.planeservice.domain.model.Plane;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneModel;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneStatus;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PlaneFacade {
    private final PlaneService planeService;
    private final PlaneModelService planeModelService;

    public PlaneFacade(PlaneService planeService, PlaneModelService planeModelService) {
        this.planeService = planeService;
        this.planeModelService = planeModelService;
    }

    public PlaneDto create(String registrationCode, int modelId) {
        PlaneModel model = planeModelService.getById(modelId);
        return PlaneMapper.toDto(planeService.create(registrationCode, model));
    }

    public PlaneDto update(int id, String registrationCode, int modelId) {
        PlaneModel model = planeModelService.getById(modelId);
        return PlaneMapper.toDto(planeService.update(id, registrationCode, model));
    }

    public void delete(int id) {
        planeService.delete(id);
    }

    public List<PlaneDto> getAll() {
        return PlaneMapper.toDtoList(planeService.getAll());
    }

    public PlaneDto getById(int id) {
        return PlaneMapper.toDto(planeService.getById(id));
    }

    public PlaneRangeCheckDto canReach(int id, int distanceKm) {
        Plane plane = planeService.getById(id);
        boolean canReach = planeService.canReach(plane, distanceKm);
        return new PlaneRangeCheckDto(plane.getId(), distanceKm, plane.getModel().getRangeKm(), canReach);
    }

    public PlaneDto takeOff(int id) {
        return PlaneMapper.toDto(planeService.takeOff(id));
    }

    public PlaneLandedDto landed(int id) {
        Plane plane = planeService.landed(id);
        boolean maintenanceTriggered = plane.getStatus() == PlaneStatus.IN_MAINTENANCE;

        return new PlaneLandedDto(
                plane.getId(),
                plane.getStatus(),
                maintenanceTriggered,
                plane.getMaintenanceUntil()
        );
    }
}
