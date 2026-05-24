package cz.muni.fi.pa165.flightservice.unitTests;

import cz.muni.fi.pa165.flightservice.application.dto.FlightCreateDTO;
import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.application.facade.FlightFacade;
import cz.muni.fi.pa165.flightservice.application.messaging.FlightEventPublisher;
import cz.muni.fi.pa165.flightservice.application.service.FlightService;
import cz.muni.fi.pa165.flightservice.application.service.ReservationService;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import cz.muni.fi.pa165.shared.messaging.events.flight.FlightCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.flight.FlightUpdatedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlightFacadeTest {

    @Mock
    private FlightService flightService;

    @Mock
    private ReservationService reservationService;

    @Mock
    private FlightEventPublisher flightEventPublisher;

    @InjectMocks
    private FlightFacade flightFacade;

    @Test
    void get_filterProvided_delegatesToService() {
        SearchFilter filter = new SearchFilter();
        List<FlightDTO> expected = List.of(FlightTestData.dto());
        when(flightService.get(filter)).thenReturn(expected);

        List<FlightDTO> result = flightFacade.get(filter);

        assertSame(expected, result);
        verify(flightService).get(filter);
        verifyNoInteractions(reservationService, flightEventPublisher);
    }

    @Test
    void get_idProvided_delegatesToService() {
        FlightDTO expected = FlightTestData.dto();
        when(flightService.get(42)).thenReturn(Optional.of(expected));

        Optional<FlightDTO> result = flightFacade.get(42);

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        verify(flightService).get(42);
        verifyNoInteractions(reservationService, flightEventPublisher);
    }

    @Test
    void create_validDto_reservesResourcesPublishesEventAndReturnsDto() {
        FlightCreateDTO createDto = FlightTestData.createDto();
        Flight created = FlightTestData.scheduledFlight();
        when(flightService.create(createDto)).thenReturn(created);

        FlightDTO result = flightFacade.create(createDto);

        assertEquals(created.getId(), result.getId());
        verify(flightService).create(createDto);
        verify(reservationService).reserveResourcesFor(created);
        verify(flightEventPublisher).publishFlightCreated(any(FlightCreatedEvent.class));
    }

    @Test
    void depart_existingFlight_reservesResourcesPublishesEventAndReturnsDto() {
        Flight updated = FlightTestData.scheduledFlight();
        when(flightService.depart(42, 0)).thenReturn(Optional.of(updated));

        Optional<FlightDTO> result = flightFacade.depart(42, 0);

        assertTrue(result.isPresent());
        assertEquals(updated.getId(), result.get().getId());
        verify(flightService).depart(42, 0);
        verify(reservationService).reserveResourcesFor(updated);
        verify(flightEventPublisher).publishFlightUpdated(any(FlightUpdatedEvent.class));
    }

    @Test
    void depart_missingFlight_returnsEmptyAndDoesNotReserveOrPublish() {
        when(flightService.depart(42, 0)).thenReturn(Optional.empty());

        Optional<FlightDTO> result = flightFacade.depart(42, 0);

        assertTrue(result.isEmpty());
        verify(flightService).depart(42, 0);
        verifyNoInteractions(reservationService, flightEventPublisher);
    }

    @Test
    void delay_existingFlight_reservesResourcesPublishesEventAndReturnsDto() {
        Flight updated = FlightTestData.scheduledFlight();
        when(flightService.delay(42)).thenReturn(Optional.of(updated));

        Optional<FlightDTO> result = flightFacade.delay(42);

        assertTrue(result.isPresent());
        verify(flightService).delay(42);
        verify(reservationService).reserveResourcesFor(updated);
        verify(flightEventPublisher).publishFlightUpdated(any(FlightUpdatedEvent.class));
    }

    @Test
    void complete_existingFlight_reservesResourcesPublishesEventAndReturnsDto() {
        Flight updated = FlightTestData.scheduledFlight();
        when(flightService.complete(42)).thenReturn(Optional.of(updated));

        Optional<FlightDTO> result = flightFacade.complete(42);

        assertTrue(result.isPresent());
        verify(flightService).complete(42);
        verify(reservationService).reserveResourcesFor(updated);
        verify(flightEventPublisher).publishFlightUpdated(any(FlightUpdatedEvent.class));
    }

    @Test
    void cancel_existingFlight_reservesResourcesPublishesEventAndReturnsDto() {
        Flight updated = FlightTestData.scheduledFlight();
        when(flightService.cancel(42)).thenReturn(Optional.of(updated));

        Optional<FlightDTO> result = flightFacade.cancel(42);

        assertTrue(result.isPresent());
        verify(flightService).cancel(42);
        verify(reservationService).reserveResourcesFor(updated);
        verify(flightEventPublisher).publishFlightUpdated(any(FlightUpdatedEvent.class));
    }

    @Test
    void setPilot_existingFlight_reservesResourcesPublishesEventAndReturnsDto() {
        Flight updated = FlightTestData.scheduledFlight();
        when(flightService.setPilot(42, 101)).thenReturn(Optional.of(updated));

        Optional<FlightDTO> result = flightFacade.setPilot(42, 101);

        assertTrue(result.isPresent());
        verify(flightService).setPilot(42, 101);
        verify(reservationService).reserveResourcesFor(updated);
        verify(flightEventPublisher).publishFlightUpdated(any(FlightUpdatedEvent.class));
    }

    @Test
    void setCoPilot_existingFlight_reservesResourcesPublishesEventAndReturnsDto() {
        Flight updated = FlightTestData.scheduledFlight();
        when(flightService.setCoPilot(42, 102)).thenReturn(Optional.of(updated));

        Optional<FlightDTO> result = flightFacade.setCoPilot(42, 102);

        assertTrue(result.isPresent());
        verify(flightService).setCoPilot(42, 102);
        verify(reservationService).reserveResourcesFor(updated);
        verify(flightEventPublisher).publishFlightUpdated(any(FlightUpdatedEvent.class));
    }

    @Test
    void addCabinCrew_existingFlight_reservesResourcesPublishesEventAndReturnsDto() {
        List<Integer> employeeIds = List.of(9, 10);
        Flight updated = FlightTestData.scheduledFlight();
        when(flightService.addCabinCrew(42, employeeIds)).thenReturn(Optional.of(updated));

        Optional<FlightDTO> result = flightFacade.addCabinCrew(42, employeeIds);

        assertTrue(result.isPresent());
        verify(flightService).addCabinCrew(42, employeeIds);
        verify(reservationService).reserveResourcesFor(updated);
        verify(flightEventPublisher).publishFlightUpdated(any(FlightUpdatedEvent.class));
    }

    @Test
    void removeCabinCrew_existingFlight_reservesResourcesPublishesEventAndReturnsDto() {
        List<Integer> employeeIds = List.of(9, 10);
        Flight updated = FlightTestData.scheduledFlight();
        when(flightService.removeCabinCrew(42, employeeIds)).thenReturn(Optional.of(updated));

        Optional<FlightDTO> result = flightFacade.removeCabinCrew(42, employeeIds);

        assertTrue(result.isPresent());
        verify(flightService).removeCabinCrew(42, employeeIds);
        verify(reservationService).reserveResourcesFor(updated);
        verify(flightEventPublisher).publishFlightUpdated(any(FlightUpdatedEvent.class));
    }

    @Test
    void reassignAircraft_existingFlight_reservesResourcesPublishesEventAndReturnsDto() {
        Flight updated = FlightTestData.scheduledFlight();
        when(flightService.reassignAircraft(42, 777)).thenReturn(Optional.of(updated));

        Optional<FlightDTO> result = flightFacade.reassignAircraft(42, 777);

        assertTrue(result.isPresent());
        verify(flightService).reassignAircraft(42, 777);
        verify(reservationService).reserveResourcesFor(updated);
        verify(flightEventPublisher).publishFlightUpdated(any(FlightUpdatedEvent.class));
    }

    @Test
    void setOrigin_existingFlight_reservesResourcesPublishesEventAndReturnsDto() {
        Flight updated = FlightTestData.scheduledFlight();
        when(flightService.setOrigin(42, 1, "B12")).thenReturn(Optional.of(updated));

        Optional<FlightDTO> result = flightFacade.setOrigin(42, 1, "B12");

        assertTrue(result.isPresent());
        verify(flightService).setOrigin(42, 1, "B12");
        verify(reservationService).reserveResourcesFor(updated);
        verify(flightEventPublisher).publishFlightUpdated(any(FlightUpdatedEvent.class));
    }

    @Test
    void setDestination_existingFlight_reservesResourcesPublishesEventAndReturnsDto() {
        Flight updated = FlightTestData.scheduledFlight();
        when(flightService.setDestination(42, 2, "A1")).thenReturn(Optional.of(updated));

        Optional<FlightDTO> result = flightFacade.setDestination(42, 2, "A1");

        assertTrue(result.isPresent());
        verify(flightService).setDestination(42, 2, "A1");
        verify(reservationService).reserveResourcesFor(updated);
        verify(flightEventPublisher).publishFlightUpdated(any(FlightUpdatedEvent.class));
    }

    @Test
    void delete_existingFlight_releasesResources() {
        when(flightService.delete(42)).thenReturn(true);

        boolean result = flightFacade.delete(42);

        assertTrue(result);
        verify(flightService).delete(42);
        verify(reservationService).releaseResourcesForFlight(42);
    }

    @Test
    void delete_missingFlight_doesNotReleaseResources() {
        when(flightService.delete(42)).thenReturn(false);

        boolean result = flightFacade.delete(42);

        assertFalse(result);
        verify(flightService).delete(42);
        verify(reservationService, never()).releaseResourcesForFlight(anyInt());
        verifyNoInteractions(flightEventPublisher);
    }
}