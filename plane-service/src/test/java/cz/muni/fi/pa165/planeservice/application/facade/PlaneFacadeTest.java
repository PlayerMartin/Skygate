package cz.muni.fi.pa165.planeservice.application.facade;

import cz.muni.fi.pa165.planeservice.application.dto.PlaneDto;
import cz.muni.fi.pa165.planeservice.application.dto.PlaneLandedDto;
import cz.muni.fi.pa165.planeservice.application.dto.PlaneRangeCheckDto;
import cz.muni.fi.pa165.planeservice.application.service.PlaneModelService;
import cz.muni.fi.pa165.planeservice.application.service.PlaneService;
import cz.muni.fi.pa165.planeservice.domain.model.Plane;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneModel;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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

    private static final PlaneModel BOEING_737 = new PlaneModel(1, "Boeing", "737-800", 189, 5400, 840);
    private static final PlaneModel AIRBUS_A320 = new PlaneModel(2, "Airbus", "A320", 180, 6100, 830);

    @Mock
    private PlaneService planeService;

    @Mock
    private PlaneModelService planeModelService;

    @Test
    void createResolvesModelAndDelegatesToService() {
        PlaneFacade facade = new PlaneFacade(planeService, planeModelService);
        Plane persisted = new Plane(7, "OK-ABC", AIRBUS_A320, PlaneStatus.AVAILABLE, null);

        when(planeModelService.getById(2)).thenReturn(AIRBUS_A320);
        when(planeService.create("OK-ABC", AIRBUS_A320)).thenReturn(persisted);

        PlaneDto result = facade.create("OK-ABC", 2);

        verify(planeModelService).getById(2);
        verify(planeService).create("OK-ABC", AIRBUS_A320);
        assertEquals(7, result.id());
        assertEquals("OK-ABC", result.registrationCode());
        assertEquals("Airbus", result.model().manufacturer());
        assertEquals(PlaneStatus.AVAILABLE, result.status());
        assertNull(result.maintenanceUntil());
    }

    @Test
    void updateResolvesModelAndDelegatesToService() {
        PlaneFacade facade = new PlaneFacade(planeService, planeModelService);
        Plane persisted = new Plane(7, "D-AIZY", BOEING_737, PlaneStatus.AVAILABLE, null);

        when(planeModelService.getById(1)).thenReturn(BOEING_737);
        when(planeService.update(7, "D-AIZY", BOEING_737)).thenReturn(persisted);

        PlaneDto result = facade.update(7, "D-AIZY", 1);

        verify(planeModelService).getById(1);
        assertEquals(7, result.id());
        assertEquals("D-AIZY", result.registrationCode());
        assertEquals("Boeing", result.model().manufacturer());
    }

    @Test
    void getAllMapsDomainPlanesToDtos() {
        PlaneFacade facade = new PlaneFacade(planeService, planeModelService);
        List<Plane> planes = List.of(
                new Plane(1, "OK-ABC", BOEING_737, PlaneStatus.AVAILABLE, null),
                new Plane(2, "D-AIZY", AIRBUS_A320, PlaneStatus.IN_USE, null)
        );

        when(planeService.getAll()).thenReturn(planes);

        List<PlaneDto> result = facade.getAll();

        assertEquals(2, result.size());
        assertEquals(1, result.get(0).id());
        assertEquals("OK-ABC", result.get(0).registrationCode());
        assertEquals(PlaneStatus.AVAILABLE, result.get(0).status());
        assertEquals(2, result.get(1).id());
        assertEquals(PlaneStatus.IN_USE, result.get(1).status());
    }

    @Test
    void getByIdMapsDomainPlaneToDto() {
        PlaneFacade facade = new PlaneFacade(planeService, planeModelService);
        Plane plane = new Plane(3, "N123EV", new PlaneModel(4, "Embraer", "E175", 88, 3700, 830),
                PlaneStatus.AVAILABLE, null);

        when(planeService.getById(3)).thenReturn(plane);

        PlaneDto result = facade.getById(3);

        assertEquals(3, result.id());
        assertEquals("N123EV", result.registrationCode());
        assertEquals("Embraer", result.model().manufacturer());
        assertEquals("E175", result.model().name());
        assertEquals(88, result.model().capacity());
        assertEquals(3700, result.model().rangeKm());
        assertEquals(830, result.model().speedKmh());
        assertEquals(PlaneStatus.AVAILABLE, result.status());
        assertNull(result.maintenanceUntil());
    }

    @Test
    void canReachBuildsRangeCheckDtoFromServiceData() {
        PlaneFacade facade = new PlaneFacade(planeService, planeModelService);
        PlaneModel longRange = new PlaneModel(3, "Boeing", "787", 250, 12000, 900);
        Plane plane = new Plane(4, "OK-XYZ", longRange, PlaneStatus.AVAILABLE, null);

        when(planeService.getById(4)).thenReturn(plane);
        when(planeService.canReach(plane, 8000)).thenReturn(true);

        PlaneRangeCheckDto result = facade.canReach(4, 8000);

        assertEquals(4, result.planeId());
        assertEquals(8000, result.distanceKm());
        assertEquals(12000, result.rangeKm());
        assertTrue(result.canReach());
    }

    @Test
    void canReachReturnsFalseWhenRangeIsInsufficient() {
        PlaneFacade facade = new PlaneFacade(planeService, planeModelService);
        PlaneModel shortRange = new PlaneModel(5, "Cessna", "172", 4, 1300, 230);
        Plane plane = new Plane(8, "N5678C", shortRange, PlaneStatus.AVAILABLE, null);

        when(planeService.getById(8)).thenReturn(plane);
        when(planeService.canReach(plane, 2000)).thenReturn(false);

        PlaneRangeCheckDto result = facade.canReach(8, 2000);

        assertEquals(8, result.planeId());
        assertEquals(2000, result.distanceKm());
        assertEquals(1300, result.rangeKm());
        assertFalse(result.canReach());
    }

    @Test
    void takeOffReturnsPlaneDtoWithRequestedId() {
        PlaneFacade facade = new PlaneFacade(planeService, planeModelService);
        Plane plane = new Plane(9, "D-AIZY", AIRBUS_A320, PlaneStatus.IN_USE, null);

        when(planeService.takeOff(9)).thenReturn(plane);

        PlaneDto result = facade.takeOff(9);

        assertEquals(9, result.id());
        assertEquals(PlaneStatus.IN_USE, result.status());
    }

    @Test
    void landedReturnsMaintenanceDetailsWhenPlaneNeedsMaintenance() {
        PlaneFacade facade = new PlaneFacade(planeService, planeModelService);
        Instant maintenanceUntil = Instant.parse("2030-01-01T10:15:30Z");
        Plane plane = new Plane(5, "N123EV", new PlaneModel(4, "Embraer", "E175", 88, 3700, 830),
                PlaneStatus.IN_MAINTENANCE, maintenanceUntil);

        when(planeService.landed(5)).thenReturn(plane);

        PlaneLandedDto result = facade.landed(5);

        assertEquals(5, result.planeId());
        assertEquals(PlaneStatus.IN_MAINTENANCE, result.status());
        assertTrue(result.maintenanceTriggered());
        assertEquals(maintenanceUntil, result.maintenanceUntil());
    }

    @Test
    void landedOmitsMaintenanceUntilWhenPlaneBecomesAvailable() {
        PlaneFacade facade = new PlaneFacade(planeService, planeModelService);
        Plane plane = new Plane(6, "N5678C", new PlaneModel(5, "Cessna", "172", 4, 1300, 230),
                PlaneStatus.AVAILABLE, null);

        when(planeService.landed(6)).thenReturn(plane);

        PlaneLandedDto result = facade.landed(6);

        assertEquals(6, result.planeId());
        assertEquals(PlaneStatus.AVAILABLE, result.status());
        assertFalse(result.maintenanceTriggered());
        assertNull(result.maintenanceUntil());
    }
}
