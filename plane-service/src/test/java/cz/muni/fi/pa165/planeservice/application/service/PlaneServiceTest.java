package cz.muni.fi.pa165.planeservice.application.service;

import cz.muni.fi.pa165.planeservice.application.messaging.PlaneEventPublisher;
import cz.muni.fi.pa165.planeservice.domain.exception.PlaneNotFoundException;
import cz.muni.fi.pa165.planeservice.domain.model.Plane;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneModel;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneStatus;
import cz.muni.fi.pa165.planeservice.domain.model.PublishedMessage;
import cz.muni.fi.pa165.planeservice.domain.repository.PlaneRepository;
import cz.muni.fi.pa165.planeservice.infrastructure.persistence.PublishedMessageJpaRepository;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlaneServiceTest {

    private static final PlaneModel BOEING_737 = new PlaneModel(1, "Boeing", "737-800", 189, 5400, 840);

    @Mock
    private PlaneRepository planeRepository;

    @Mock
    private PlaneEventPublisher eventPublisher;

    @Mock
    private PublishedMessageJpaRepository messageRepository;

    @Test
    void createBuildsPlaneAndDelegatesToRepository() {
        PlaneService planeService = new PlaneService(planeRepository, eventPublisher, messageRepository);

        when(planeRepository.create(any(Plane.class))).thenAnswer(inv -> {
            Plane p = inv.getArgument(0);
            return p.withId(1);
        });

        Plane result = planeService.create("OK-ABC", BOEING_737);

        ArgumentCaptor<Plane> captor = ArgumentCaptor.forClass(Plane.class);
        verify(planeRepository).create(captor.capture());
        Plane created = captor.getValue();

        assertEquals("OK-ABC", created.getRegistrationCode());
        assertEquals(BOEING_737, created.getModel());
        assertEquals(PlaneStatus.AVAILABLE, created.getStatus());
        assertNull(created.getMaintenanceUntil());
        assertEquals(1, result.getId());
    }

    @Test
    void updatePreservesExistingStatusAndMaintenanceUntil() {
        PlaneService planeService = new PlaneService(planeRepository, eventPublisher, messageRepository);
        Instant maintenanceUntil = Instant.parse("2030-01-01T10:15:30Z");
        Plane existing = plane(7, PlaneStatus.IN_MAINTENANCE, maintenanceUntil);
        PlaneModel newModel = new PlaneModel(2, "Airbus", "A320", 180, 6100, 830);

        when(planeRepository.getById(7)).thenReturn(Optional.of(existing));
        when(planeRepository.update(any(Plane.class))).thenAnswer(inv -> inv.getArgument(0));

        Plane result = planeService.update(7, "D-AIZY", newModel);

        ArgumentCaptor<Plane> captor = ArgumentCaptor.forClass(Plane.class);
        verify(planeRepository).update(captor.capture());
        Plane persisted = captor.getValue();

        assertEquals(7, persisted.getId());
        assertEquals("D-AIZY", persisted.getRegistrationCode());
        assertEquals(newModel, persisted.getModel());
        assertEquals(PlaneStatus.IN_MAINTENANCE, persisted.getStatus());
        assertEquals(maintenanceUntil, persisted.getMaintenanceUntil());
        assertEquals(persisted, result);
    }

    @Test
    void getAllResolvesExpiredMaintenanceAndPersistsAvailableStatus() {
        PlaneService planeService = new PlaneService(planeRepository, eventPublisher, messageRepository);
        Plane expiredMaintenancePlane = plane(4, PlaneStatus.IN_MAINTENANCE, Instant.now().minus(2, ChronoUnit.HOURS));

        when(planeRepository.getAll()).thenReturn(List.of(expiredMaintenancePlane));
        when(planeRepository.update(any(Plane.class))).thenAnswer(inv -> inv.getArgument(0));

        List<Plane> result = planeService.getAll();

        verify(planeRepository).update(any(Plane.class));
        assertEquals(1, result.size());
        assertEquals(PlaneStatus.AVAILABLE, result.getFirst().getStatus());
        assertNull(result.getFirst().getMaintenanceUntil());
    }

    @Test
    void getByIdThrowsWhenPlaneDoesNotExist() {
        PlaneService planeService = new PlaneService(planeRepository, eventPublisher, messageRepository);

        when(planeRepository.getById(3)).thenReturn(Optional.empty());

        PlaneNotFoundException exception = assertThrows(PlaneNotFoundException.class, () -> planeService.getById(3));

        assertEquals("Plane with id 3 does not exist", exception.getMessage());
    }

    @Test
    void canReachReturnsTrueWhenRangeIsSufficient() {
        PlaneService planeService = new PlaneService(planeRepository, eventPublisher, messageRepository);
        Plane plane = plane(2, PlaneStatus.AVAILABLE, null);

        assertTrue(planeService.canReach(plane, 5400));
        assertFalse(planeService.canReach(plane, 5401));
    }

    @Test
    void takeOffMarksAvailablePlaneAsInUse() {
        PlaneService planeService = new PlaneService(planeRepository, eventPublisher, messageRepository);
        Plane plane = plane(5, PlaneStatus.AVAILABLE, null);

        when(planeRepository.getById(5)).thenReturn(Optional.of(plane));
        when(planeRepository.update(any(Plane.class))).thenAnswer(inv -> inv.getArgument(0));

        Plane result = planeService.takeOff(5);

        verify(planeRepository).update(any(Plane.class));
        assertEquals(PlaneStatus.IN_USE, result.getStatus());
        assertNull(result.getMaintenanceUntil());
    }

    @Test
    void takeOffRejectsPlaneInMaintenance() {
        PlaneService planeService = new PlaneService(planeRepository, eventPublisher, messageRepository);
        Plane plane = plane(5, PlaneStatus.IN_MAINTENANCE, Instant.now().plus(1, ChronoUnit.HOURS));

        when(planeRepository.getById(5)).thenReturn(Optional.of(plane));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> planeService.takeOff(5));

        assertEquals("Plane with id 5 is in maintenance", exception.getMessage());
        verify(planeRepository, never()).update(any(Plane.class));
    }

    @Test
    void landedRejectsPlaneNotInUse() {
        PlaneService planeService = new PlaneService(planeRepository, eventPublisher, messageRepository);
        Plane available = plane(8, PlaneStatus.AVAILABLE, null);
        Plane crashed = plane(9, PlaneStatus.CRASHED, null);
        Plane inMaintenance = plane(10, PlaneStatus.IN_MAINTENANCE, Instant.now().plus(1, ChronoUnit.HOURS));

        when(planeRepository.getById(8)).thenReturn(Optional.of(available));
        when(planeRepository.getById(9)).thenReturn(Optional.of(crashed));
        when(planeRepository.getById(10)).thenReturn(Optional.of(inMaintenance));

        assertThrows(IllegalArgumentException.class, () -> planeService.landed(8));
        assertThrows(IllegalArgumentException.class, () -> planeService.landed(9));
        assertThrows(IllegalArgumentException.class, () -> planeService.landed(10));
        verify(planeRepository, never()).update(any(Plane.class));
    }

    private static Plane plane(int id, PlaneStatus status, Instant maintenanceUntil) {
        return new Plane(id, "REG-" + id, BOEING_737, status, maintenanceUntil);
    }
}
