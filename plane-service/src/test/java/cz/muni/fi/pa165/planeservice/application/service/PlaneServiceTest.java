package cz.muni.fi.pa165.planeservice.application.service;

import cz.muni.fi.pa165.planeservice.domain.model.Plane;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneStatus;
import cz.muni.fi.pa165.planeservice.domain.repository.PlaneRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlaneServiceTest {

    @Mock
    private PlaneRepository planeRepository;

    @Test
    void createDelegatesToRepository() {
        PlaneService planeService = new PlaneService(planeRepository);
        Plane plane = plane(1, PlaneStatus.AVAILABLE, null);

        when(planeRepository.create(plane)).thenReturn(plane);

        Plane result = planeService.create(plane);

        assertSame(plane, result);
        verify(planeRepository).create(plane);
    }

    @Test
    void updatePreservesExistingStatusAndMaintenanceUntil() {
        PlaneService planeService = new PlaneService(planeRepository);
        Instant maintenanceUntil = Instant.parse("2030-01-01T10:15:30Z");
        Plane existing = plane(7, PlaneStatus.IN_MAINTENANCE, maintenanceUntil);
        Plane incoming = new Plane(99, "Updated Name", "Updated Manufacturer", "Updated Model", 210, 8000, 910,
                PlaneStatus.AVAILABLE, null);

        when(planeRepository.getById(7)).thenReturn(Optional.of(existing));
        when(planeRepository.update(anyInt(), any(Plane.class))).thenAnswer(invocation -> invocation.getArgument(1));

        Plane result = planeService.update(7, incoming);

        ArgumentCaptor<Plane> planeCaptor = ArgumentCaptor.forClass(Plane.class);
        verify(planeRepository).update(org.mockito.ArgumentMatchers.eq(7), planeCaptor.capture());
        Plane persisted = planeCaptor.getValue();

        assertEquals(7, persisted.getId());
        assertEquals("Updated Name", persisted.getName());
        assertEquals("Updated Manufacturer", persisted.getManufacturer());
        assertEquals("Updated Model", persisted.getModel());
        assertEquals(210, persisted.getCapacity());
        assertEquals(8000, persisted.getRangeKm());
        assertEquals(910, persisted.getSpeedKmh());
        assertEquals(PlaneStatus.IN_MAINTENANCE, persisted.getStatus());
        assertEquals(maintenanceUntil, persisted.getMaintenanceUntil());
        assertSame(persisted, result);
    }

    @Test
    void getAllResolvesExpiredMaintenanceAndPersistsAvailableStatus() {
        PlaneService planeService = new PlaneService(planeRepository);
        Plane expiredMaintenancePlane = plane(4, PlaneStatus.IN_MAINTENANCE, Instant.now().minus(2, ChronoUnit.HOURS));

        when(planeRepository.getAll()).thenReturn(List.of(expiredMaintenancePlane));
        when(planeRepository.update(anyInt(), any(Plane.class))).thenAnswer(invocation -> invocation.getArgument(1));

        List<Plane> result = planeService.getAll();

        verify(planeRepository).update(org.mockito.ArgumentMatchers.eq(4), any(Plane.class));
        assertEquals(1, result.size());
        assertEquals(PlaneStatus.AVAILABLE, result.getFirst().getStatus());
        assertNull(result.getFirst().getMaintenanceUntil());
    }

    @Test
    void getByIdThrowsWhenPlaneDoesNotExist() {
        PlaneService planeService = new PlaneService(planeRepository);

        when(planeRepository.getById(3)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> planeService.getById(3));

        assertEquals("Plane with id 3 does not exist", exception.getMessage());
    }

    @Test
    void canReachReturnsTrueWhenRangeIsSufficient() {
        PlaneService planeService = new PlaneService(planeRepository);
        Plane plane = plane(2, PlaneStatus.AVAILABLE, null);

        when(planeRepository.getById(2)).thenReturn(Optional.of(plane));

        assertTrue(planeService.canReach(2, 5400));
        assertFalse(planeService.canReach(2, 5401));
    }

    @Test
    void takeOffMarksAvailablePlaneAsInUse() {
        PlaneService planeService = new PlaneService(planeRepository);
        Plane plane = plane(5, PlaneStatus.AVAILABLE, null);

        when(planeRepository.getById(5)).thenReturn(Optional.of(plane));
        when(planeRepository.update(anyInt(), any(Plane.class))).thenAnswer(invocation -> invocation.getArgument(1));

        Plane result = planeService.takeOff(5);

        verify(planeRepository).update(org.mockito.ArgumentMatchers.eq(5), any(Plane.class));
        assertEquals(PlaneStatus.IN_USE, result.getStatus());
        assertNull(result.getMaintenanceUntil());
    }

    @Test
    void takeOffRejectsPlaneInMaintenance() {
        PlaneService planeService = new PlaneService(planeRepository);
        Plane plane = plane(5, PlaneStatus.IN_MAINTENANCE, Instant.now().plus(1, ChronoUnit.HOURS));

        when(planeRepository.getById(5)).thenReturn(Optional.of(plane));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> planeService.takeOff(5));

        assertEquals("Plane with id 5 is in maintenance", exception.getMessage());
        verify(planeRepository, never()).update(anyInt(), any(Plane.class));
    }

    @Test
    void landedRejectsCrashedPlane() {
        PlaneService planeService = new PlaneService(planeRepository);
        Plane plane = plane(8, PlaneStatus.CRASHED, null);

        when(planeRepository.getById(8)).thenReturn(Optional.of(plane));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> planeService.landed(8));

        assertEquals("Plane with id 8 is crashed and cannot land", exception.getMessage());
        verify(planeRepository, never()).update(anyInt(), any(Plane.class));
    }

    private static Plane plane(int id, PlaneStatus status, Instant maintenanceUntil) {
        return new Plane(id, "Plane " + id, "Boeing", "737-800", 189, 5400, 840, status, maintenanceUntil);
    }
}
