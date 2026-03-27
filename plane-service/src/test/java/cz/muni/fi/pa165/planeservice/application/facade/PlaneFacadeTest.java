package cz.muni.fi.pa165.planeservice.application.facade;

import cz.muni.fi.pa165.planeservice.application.dto.PlaneDto;
import cz.muni.fi.pa165.planeservice.application.dto.PlaneLandedDto;
import cz.muni.fi.pa165.planeservice.application.dto.PlaneRangeCheckDto;
import cz.muni.fi.pa165.planeservice.application.service.PlaneService;
import cz.muni.fi.pa165.planeservice.domain.model.Plane;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlaneFacadeTest {

    @Mock
    private PlaneService planeService;

    @Test
    void createMapsDtoToDomainAndBack() {
        PlaneFacade planeFacade = new PlaneFacade(planeService);
        PlaneDto input = new PlaneDto(null, "Airbus A320", "Airbus", "A320", 180, 6100, 830, "AVAILABLE", null);
        Plane persisted = new Plane(7, "Airbus A320", "Airbus", "A320", 180, 6100, 830, PlaneStatus.AVAILABLE, null);

        when(planeService.create(org.mockito.ArgumentMatchers.any(Plane.class))).thenReturn(persisted);

        PlaneDto result = planeFacade.create(input);

        ArgumentCaptor<Plane> planeCaptor = ArgumentCaptor.forClass(Plane.class);
        verify(planeService).create(planeCaptor.capture());
        Plane sentToService = planeCaptor.getValue();

        assertNull(sentToService.getId());
        assertEquals("Airbus A320", sentToService.getName());
        assertEquals("Airbus", sentToService.getManufacturer());
        assertEquals("A320", sentToService.getModel());
        assertEquals(180, sentToService.getCapacity());
        assertEquals(6100, sentToService.getRangeKm());
        assertEquals(830, sentToService.getSpeedKmh());
        assertEquals(PlaneStatus.AVAILABLE, sentToService.getStatus());

        assertEquals(7, result.id());
        assertEquals("AVAILABLE", result.status());
        assertNull(result.maintenanceUntil());
    }

    @Test
    void updateMapsDtoToDomainAndBack() {
        PlaneFacade planeFacade = new PlaneFacade(planeService);
        PlaneDto input = new PlaneDto(7, "Updated Plane", "Boeing", "787", 250, 12000, 900, "AVAILABLE", null);
        Plane persisted = new Plane(7, "Updated Plane", "Boeing", "787", 250, 12000, 900, PlaneStatus.AVAILABLE, null);

        when(planeService.update(org.mockito.ArgumentMatchers.eq(7), org.mockito.ArgumentMatchers.any(Plane.class)))
                .thenReturn(persisted);

        PlaneDto result = planeFacade.update(7, input);

        ArgumentCaptor<Plane> planeCaptor = ArgumentCaptor.forClass(Plane.class);
        verify(planeService).update(org.mockito.ArgumentMatchers.eq(7), planeCaptor.capture());
        Plane sentToService = planeCaptor.getValue();

        assertEquals(7, sentToService.getId());
        assertEquals("Updated Plane", sentToService.getName());
        assertEquals("Boeing", sentToService.getManufacturer());
        assertEquals("787", sentToService.getModel());
        assertEquals(250, sentToService.getCapacity());
        assertEquals(12000, sentToService.getRangeKm());
        assertEquals(900, sentToService.getSpeedKmh());
        assertEquals(PlaneStatus.AVAILABLE, sentToService.getStatus());

        assertEquals(7, result.id());
        assertEquals("AVAILABLE", result.status());
        assertNull(result.maintenanceUntil());
    }

    @Test
    void getAllMapsDomainPlanesToDtos() {
        PlaneFacade planeFacade = new PlaneFacade(planeService);
        List<Plane> planes = List.of(
                new Plane(1, "Plane 1", "Boeing", "737-800", 189, 5400, 840, PlaneStatus.AVAILABLE, null),
                new Plane(2, "Plane 2", "Airbus", "A320", 180, 6100, 830, PlaneStatus.IN_USE, null)
        );

        when(planeService.getAll()).thenReturn(planes);

        List<PlaneDto> result = planeFacade.getAll();

        assertEquals(2, result.size());
        assertEquals(1, result.get(0).id());
        assertEquals("AVAILABLE", result.get(0).status());
        assertEquals(2, result.get(1).id());
        assertEquals("IN_USE", result.get(1).status());
    }

    @Test
    void getByIdMapsDomainPlaneToDto() {
        PlaneFacade planeFacade = new PlaneFacade(planeService);
        Plane plane = new Plane(3, "Plane 3", "Embraer", "E175", 88, 3700, 830, PlaneStatus.AVAILABLE, null);

        when(planeService.getById(3)).thenReturn(plane);

        PlaneDto result = planeFacade.getById(3);

        assertEquals(3, result.id());
        assertEquals("Plane 3", result.name());
        assertEquals("Embraer", result.manufacturer());
        assertEquals("E175", result.model());
        assertEquals(88, result.capacity());
        assertEquals(3700, result.rangeKm());
        assertEquals(830, result.speedKmh());
        assertEquals("AVAILABLE", result.status());
        assertNull(result.maintenanceUntil());
    }

    @Test
    void canReachBuildsRangeCheckDtoFromServiceData() {
        PlaneFacade planeFacade = new PlaneFacade(planeService);
        Plane plane = new Plane(4, "Plane 4", "Boeing", "787", 250, 12000, 900, PlaneStatus.AVAILABLE, null);

        when(planeService.getById(4)).thenReturn(plane);
        when(planeService.canReach(4, 8000)).thenReturn(true);

        PlaneRangeCheckDto result = planeFacade.canReach(4, 8000);

        assertEquals(4, result.planeId());
        assertEquals(8000, result.distanceKm());
        assertEquals(12000, result.rangeKm());
        assertTrue(result.canReach());
    }

    @Test
    void canReachReturnsFalseWhenRangeIsInsufficient() {
        PlaneFacade planeFacade = new PlaneFacade(planeService);
        Plane plane = new Plane(8, "Plane 8", "Cessna", "172", 4, 1300, 230, PlaneStatus.AVAILABLE, null);

        when(planeService.getById(8)).thenReturn(plane);
        when(planeService.canReach(8, 2000)).thenReturn(false);

        PlaneRangeCheckDto result = planeFacade.canReach(8, 2000);

        assertEquals(8, result.planeId());
        assertEquals(2000, result.distanceKm());
        assertEquals(1300, result.rangeKm());
        assertFalse(result.canReach());
    }

    @Test
    void takeOffReturnsPlaneDtoWithRequestedId() {
        PlaneFacade planeFacade = new PlaneFacade(planeService);
        Plane plane = new Plane(9, "Plane 9", "Airbus", "A320", 180, 6100, 830, PlaneStatus.IN_USE, null);

        when(planeService.takeOff(9)).thenReturn(plane);

        PlaneDto result = planeFacade.takeOff(9);

        assertEquals(9, result.id());
        assertEquals("IN_USE", result.status());
    }

    @Test
    void landedReturnsMaintenanceDetailsWhenPlaneNeedsMaintenance() {
        PlaneFacade planeFacade = new PlaneFacade(planeService);
        Instant maintenanceUntil = Instant.parse("2030-01-01T10:15:30Z");
        Plane plane = new Plane(5, "Plane 5", "Embraer", "E175", 88, 3700, 830,
                PlaneStatus.IN_MAINTENANCE, maintenanceUntil);

        when(planeService.landed(5)).thenReturn(plane);

        PlaneLandedDto result = planeFacade.landed(5);

        assertEquals(5, result.planeId());
        assertEquals("IN_MAINTENANCE", result.status());
        assertTrue(result.maintenanceTriggered());
        assertEquals("2030-01-01T10:15:30Z", result.maintenanceUntil());
    }

    @Test
    void landedOmitsMaintenanceUntilWhenPlaneBecomesAvailable() {
        PlaneFacade planeFacade = new PlaneFacade(planeService);
        Plane plane = new Plane(6, "Plane 6", "Cessna", "172", 4, 1300, 230, PlaneStatus.AVAILABLE, null);

        when(planeService.landed(6)).thenReturn(plane);

        PlaneLandedDto result = planeFacade.landed(6);

        assertEquals(6, result.planeId());
        assertEquals("AVAILABLE", result.status());
        assertFalse(result.maintenanceTriggered());
        assertNull(result.maintenanceUntil());
    }
}
