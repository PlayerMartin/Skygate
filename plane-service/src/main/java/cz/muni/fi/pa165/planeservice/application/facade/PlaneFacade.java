package cz.muni.fi.pa165.planeservice.application.facade;

import cz.muni.fi.pa165.planeservice.application.dto.PlaneDto;
import cz.muni.fi.pa165.planeservice.application.dto.PlaneLandedDto;
import cz.muni.fi.pa165.planeservice.application.dto.PlaneRangeCheckDto;
import cz.muni.fi.pa165.planeservice.application.mapper.PlaneMapper;
import cz.muni.fi.pa165.planeservice.application.service.PlaneService;
import cz.muni.fi.pa165.planeservice.domain.model.Plane;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneStatus;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PlaneFacade {
    private final PlaneService planeService;

    public PlaneFacade(PlaneService planeService) {
        this.planeService = planeService;
    }

    public PlaneDto create(PlaneDto planeDto) {
        Plane plane = PlaneMapper.toDomain(planeDto);
        return PlaneMapper.toDto(planeService.create(plane));
    }

    public PlaneDto update(int id, PlaneDto planeDto) {
        Plane plane = PlaneMapper.toDomain(planeDto);
        return PlaneMapper.toDto(planeService.update(id, plane));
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
        boolean canReach = planeService.canReach(id, distanceKm);
        return new PlaneRangeCheckDto(plane.getId(), distanceKm, plane.getRangeKm(), canReach);
    }

    public PlaneDto takeOff(int id) {
        return PlaneMapper.toDto(planeService.takeOff(id));
    }

    public PlaneLandedDto landed(int id) {
        Plane plane = planeService.landed(id);
        boolean maintenanceTriggered = plane.getStatus() == PlaneStatus.IN_MAINTENANCE;

        String maintenanceUntil = null;
        if (maintenanceTriggered && plane.getMaintenanceUntil() != null) {
            maintenanceUntil = plane.getMaintenanceUntil().toString();
        }

        return new PlaneLandedDto(
                plane.getId(),
                plane.getStatus().name(),
                maintenanceTriggered,
                maintenanceUntil
        );
    }
}
