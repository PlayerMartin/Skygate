package cz.muni.fi.pa165.flightservice.unitTests;

import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.application.messaging.FlightEventPublisher;
import cz.muni.fi.pa165.flightservice.application.service.FlightService;
import cz.muni.fi.pa165.flightservice.application.service.ReservationService;
import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.repository.AircraftRepository;
import cz.muni.fi.pa165.flightservice.domain.repository.AirportRepository;
import cz.muni.fi.pa165.flightservice.domain.repository.EmployeeRepository;
import cz.muni.fi.pa165.flightservice.domain.repository.FlightRepository;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import cz.muni.fi.pa165.shared.enums.flight.FlightStatus;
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
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlightServiceTest {

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private AircraftRepository aircraftRepository;

    @Mock
    private AirportRepository airportRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private ReservationService reservationService;

    @Mock
    private FlightEventPublisher flightEventPublisher;

    @InjectMocks
    private FlightService flightService;

    @Test
    void get_filterProvided_returnsMappedFlights() {
        SearchFilter filter = new SearchFilter();
        when(flightRepository.get(filter)).thenReturn(List.of(FlightTestData.scheduledFlight()));

        List<FlightDTO> result = flightService.get(filter);

        assertEquals(1, result.size());
        assertEquals(42, result.get(0).getId());
        assertEquals("A10", result.get(0).getDepartureGateCode());
        verify(flightRepository).get(filter);
    }

    @Test
    void get_flightMissing_returnsEmpty() {
        when(flightRepository.get(42)).thenReturn(Optional.empty());

        Optional<FlightDTO> result = flightService.get(42);

        assertTrue(result.isEmpty());
        verify(flightRepository).get(42);
    }

    @Test
    void create_validDto_callsRepositoryAddAndReturnsCreatedFlight() {
        stubResolvers();
        when(flightRepository.create(any(Flight.class))).thenReturn(Optional.of(FlightTestData.scheduledFlight()));

        FlightDTO result = flightService.create(FlightTestData.createDto());

        assertEquals(42, result.getId());
        assertEquals(1, result.getOriginId());
        assertEquals(2, result.getDestinationId());
        assertEquals(FlightStatus.SCHEDULED, result.getStatus());

        verify(reservationService).validateReservationAvailability(any(Flight.class));
        verify(flightRepository).create(any(Flight.class));
        verify(reservationService).syncReservationsForFlight(any(Flight.class));
        verify(flightEventPublisher).publishFlightCreated(any(FlightCreatedEvent.class));
    }

    @Test
    void create_repositoryRejectsFlight_throwsIllegalStateException() {
        stubResolvers();
        when(flightRepository.create(any(Flight.class))).thenReturn(Optional.empty());

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> flightService.create(FlightTestData.createDto()));

        assertEquals("Failed to create flight", ex.getMessage());
        verify(reservationService).validateReservationAvailability(any(Flight.class));
        verify(flightRepository).create(any(Flight.class));
        verify(reservationService, never()).syncReservationsForFlight(any(Flight.class));
    }

    @Test
    void depart_flightMissing_returnsEmpty() {
        when(flightRepository.get(42)).thenReturn(Optional.empty());

        Optional<FlightDTO> result = flightService.depart(42, 0);

        assertTrue(result.isEmpty());
        verify(flightRepository).get(42);
        verify(flightRepository, never()).update(any(Flight.class));
        verify(reservationService, never()).validateReservationAvailability(any(Flight.class));
        verify(reservationService, never()).syncReservationsForFlight(any(Flight.class));
    }

    @Test
    void depart_scheduledFlight_updatesFlightAndPersistsChanges() {
        Flight flight = FlightTestData.scheduledFlight();
        when(flightRepository.get(42)).thenReturn(Optional.of(flight));
        when(flightRepository.update(flight)).thenReturn(Optional.of(flight));

        Optional<FlightDTO> result = flightService.depart(42, 0);

        assertTrue(result.isPresent());
        assertEquals(FlightStatus.IN_PROGRESS, result.get().getStatus());
        assertNotNull(result.get().getActualDeparture());
        verify(reservationService).validateReservationAvailability(flight);
        verify(flightRepository).update(flight);
        verify(reservationService).syncReservationsForFlight(flight);
        verify(flightEventPublisher).publishFlightUpdated(any(FlightUpdatedEvent.class));
    }

    @Test
    void delay_scheduledFlight_changesStatusAndPersistsChanges() {
        Flight flight = FlightTestData.scheduledFlight();
        when(flightRepository.get(42)).thenReturn(Optional.of(flight));
        when(flightRepository.update(flight)).thenReturn(Optional.of(flight));

        Optional<FlightDTO> result = flightService.delay(42);

        assertTrue(result.isPresent());
        assertEquals(FlightStatus.DELAYED, result.get().getStatus());
        verify(reservationService).validateReservationAvailability(flight);
        verify(flightRepository).update(flight);
        verify(reservationService).syncReservationsForFlight(flight);
        verify(flightEventPublisher).publishFlightUpdated(any(FlightUpdatedEvent.class));
    }

    @Test
    void complete_inProgressFlight_setsActualArrivalAndPersistsChanges() {
        Flight flight = FlightTestData.scheduledFlight();
        flight.depart(FlightTestData.SCHEDULED_DEPARTURE, 0);
        when(flightRepository.get(42)).thenReturn(Optional.of(flight));
        when(flightRepository.update(flight)).thenReturn(Optional.of(flight));

        Optional<FlightDTO> result = flightService.complete(42);

        assertTrue(result.isPresent());
        assertEquals(FlightStatus.COMPLETED, result.get().getStatus());
        assertNotNull(result.get().getActualArrival());
        verify(reservationService).validateReservationAvailability(flight);
        verify(flightRepository).update(flight);
        verify(reservationService).syncReservationsForFlight(flight);
        verify(flightEventPublisher).publishFlightUpdated(any(FlightUpdatedEvent.class));
    }

    @Test
    void depart_repositoryUpdateFails_returnsEmpty() {
        Flight flight = FlightTestData.scheduledFlight();
        when(flightRepository.get(42)).thenReturn(Optional.of(flight));
        when(flightRepository.update(flight)).thenReturn(Optional.empty());

        Optional<FlightDTO> result = flightService.depart(42, 0);

        assertTrue(result.isEmpty());
        verify(reservationService).validateReservationAvailability(flight);
        verify(flightRepository).update(flight);
        verify(reservationService, never()).syncReservationsForFlight(any(Flight.class));
        verify(flightEventPublisher, never()).publishFlightUpdated(any(FlightUpdatedEvent.class));
    }

    @Test
    void cancel_inProgressFlight_throwsIllegalStateException() {
        Flight flight = FlightTestData.scheduledFlight();
        flight.depart(FlightTestData.SCHEDULED_DEPARTURE, 0);
        when(flightRepository.get(42)).thenReturn(Optional.of(flight));

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> flightService.cancel(42));

        assertTrue(ex.getMessage().contains("Operation not allowed"));
        verify(flightRepository, never()).update(any(Flight.class));
        verify(reservationService, never()).validateReservationAvailability(any(Flight.class));
        verify(reservationService, never()).syncReservationsForFlight(any(Flight.class));
    }

    @Test
    void addCabinCrew_flightExists_addsCrewMembersAndPersistsChanges() {
        Flight flight = FlightTestData.scheduledFlight();
        when(flightRepository.get(42)).thenReturn(Optional.of(flight));
        when(employeeRepository.getByForeignId(9)).thenReturn(Optional.of(FlightTestData.flightAttendant(9)));
        when(flightRepository.update(flight)).thenReturn(Optional.of(flight));

        Optional<FlightDTO> result = flightService.addCabinCrew(42, List.of(9));

        assertTrue(result.isPresent());
        assertTrue(result.get().getCabinCrewIds().contains(9));
        verify(reservationService).validateReservationAvailability(flight);
        verify(flightRepository).update(flight);
        verify(reservationService).syncReservationsForFlight(flight);
        verify(flightEventPublisher).publishFlightUpdated(any(FlightUpdatedEvent.class));
    }

    @Test
    void removeCabinCrew_flightExists_removesCrewMembersAndPersistsChanges() {
        Flight flight = FlightTestData.scheduledFlight();
        Employee emp9 = FlightTestData.flightAttendant(9);
        flight.addCabinCrew(emp9);
        when(flightRepository.get(42)).thenReturn(Optional.of(flight));
        when(employeeRepository.getByForeignId(9)).thenReturn(Optional.of(emp9));
        when(employeeRepository.getByForeignId(103)).thenReturn(Optional.of(FlightTestData.flightAttendant(103)));
        when(employeeRepository.getByForeignId(104)).thenReturn(Optional.of(FlightTestData.flightAttendant(104)));
        when(flightRepository.update(flight)).thenReturn(Optional.of(flight));

        Optional<FlightDTO> result = flightService.removeCabinCrew(42, List.of(9, 103, 104));

        assertTrue(result.isPresent());
        assertTrue(result.get().getCabinCrewIds().isEmpty());
        verify(reservationService).validateReservationAvailability(flight);
        verify(flightRepository).update(flight);
        verify(reservationService).syncReservationsForFlight(flight);
        verify(flightEventPublisher).publishFlightUpdated(any(FlightUpdatedEvent.class));
    }

    @Test
    void reassignAircraft_flightExists_changesAircraftAndPersistsChanges() {
        Flight flight = FlightTestData.scheduledFlight();
        when(flightRepository.get(42)).thenReturn(Optional.of(flight));
        when(aircraftRepository.getByForeignId(777)).thenReturn(Optional.of(FlightTestData.aircraft(777)));
        when(flightRepository.update(flight)).thenReturn(Optional.of(flight));

        Optional<FlightDTO> result = flightService.reassignAircraft(42, 777);

        assertTrue(result.isPresent());
        assertEquals(777, result.get().getAircraftId());
        verify(reservationService).validateReservationAvailability(flight);
        verify(flightRepository).update(flight);
        verify(reservationService).syncReservationsForFlight(flight);
        verify(flightEventPublisher).publishFlightUpdated(any(FlightUpdatedEvent.class));
    }

    @Test
    void setOrigin_flightExists_changesOriginAndPersistsChanges() {
        Flight flight = FlightTestData.scheduledFlight();
        Airport origin99 = FlightTestData.prague(99);
        when(flightRepository.get(42)).thenReturn(Optional.of(flight));
        when(airportRepository.getByForeignId(99)).thenReturn(Optional.of(origin99));
        when(flightRepository.update(flight)).thenReturn(Optional.of(flight));

        Optional<FlightDTO> result = flightService.setOrigin(42, 99, "B12");

        assertTrue(result.isPresent());
        assertEquals(99, result.get().getOriginId());
        assertEquals("B12", result.get().getDepartureGateCode());
        verify(reservationService).validateReservationAvailability(flight);
        verify(flightRepository).update(flight);
        verify(reservationService).syncReservationsForFlight(flight);
        verify(flightEventPublisher).publishFlightUpdated(any(FlightUpdatedEvent.class));
    }

    @Test
    void setDestination_flightExists_changesDestinationAndPersistsChanges() {
        Flight flight = FlightTestData.scheduledFlight();
        Airport dest88 = FlightTestData.newYork(88);
        when(flightRepository.get(42)).thenReturn(Optional.of(flight));
        when(airportRepository.getByForeignId(88)).thenReturn(Optional.of(dest88));
        when(flightRepository.update(flight)).thenReturn(Optional.of(flight));

        Optional<FlightDTO> result = flightService.setDestination(42, 88, "B20");

        assertTrue(result.isPresent());
        assertEquals(88, result.get().getDestinationId());
        assertEquals("B20", result.get().getArrivalGateCode());
        verify(reservationService).validateReservationAvailability(flight);
        verify(flightRepository).update(flight);
        verify(reservationService).syncReservationsForFlight(flight);
        verify(flightEventPublisher).publishFlightUpdated(any(FlightUpdatedEvent.class));
    }

    @Test
    void create_flightExceedsAircraftRange_throwsException() {
        when(airportRepository.getByForeignId(1)).thenReturn(Optional.of(FlightTestData.prague(1)));
        when(airportRepository.getByForeignId(2)).thenReturn(Optional.of(FlightTestData.newYork(2)));
        when(aircraftRepository.getByForeignId(100)).thenReturn(Optional.of(new Aircraft(100, 180, 3000, 900)));
        when(employeeRepository.getByForeignId(101)).thenReturn(Optional.of(FlightTestData.captain(101)));
        when(employeeRepository.getByForeignId(102)).thenReturn(Optional.of(FlightTestData.coPilot(102)));
        when(employeeRepository.getByForeignId(103)).thenReturn(Optional.of(FlightTestData.flightAttendant(103)));
        when(employeeRepository.getByForeignId(104)).thenReturn(Optional.of(FlightTestData.flightAttendant(104)));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> flightService.create(FlightTestData.createDto()));

        assertTrue(ex.getMessage().contains("exceeds aircraft range"));
        verify(flightRepository, never()).create(any(Flight.class));
        verify(reservationService, never()).validateReservationAvailability(any(Flight.class));
        verify(reservationService, never()).syncReservationsForFlight(any(Flight.class));
    }

    @Test
    void delete_repositoryReturnsTrue_returnsTrueAndDeletesReservations() {
        when(flightRepository.delete(42)).thenReturn(true);

        boolean result = flightService.delete(42);

        assertTrue(result);
        verify(flightRepository).delete(42);
        verify(reservationService).deleteResourceUnavailability(42);
    }

    @Test
    void delete_repositoryReturnsFalse_returnsFalseAndDoesNotDeleteReservations() {
        when(flightRepository.delete(42)).thenReturn(false);

        boolean result = flightService.delete(42);

        assertFalse(result);
        verify(flightRepository).delete(42);
        verify(reservationService, never()).deleteResourceUnavailability(anyInt());
    }

    private void stubResolvers() {
        when(airportRepository.getByForeignId(1)).thenReturn(Optional.of(FlightTestData.prague(1)));
        when(airportRepository.getByForeignId(2)).thenReturn(Optional.of(FlightTestData.newYork(2)));
        when(aircraftRepository.getByForeignId(100)).thenReturn(Optional.of(FlightTestData.aircraft(100)));
        when(employeeRepository.getByForeignId(101)).thenReturn(Optional.of(FlightTestData.captain(101)));
        when(employeeRepository.getByForeignId(102)).thenReturn(Optional.of(FlightTestData.coPilot(102)));
        when(employeeRepository.getByForeignId(103)).thenReturn(Optional.of(FlightTestData.flightAttendant(103)));
        when(employeeRepository.getByForeignId(104)).thenReturn(Optional.of(FlightTestData.flightAttendant(104)));
    }
}