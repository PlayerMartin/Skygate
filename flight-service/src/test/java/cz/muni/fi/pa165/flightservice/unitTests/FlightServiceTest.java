package cz.muni.fi.pa165.flightservice.unitTests;

import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.application.service.FlightService;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.repository.FlightRepository;
import cz.muni.fi.pa165.flightservice.domain.utils.FlightStatus;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 *
 * @author Vladimir Borek
 */
@ExtendWith(MockitoExtension.class)
class FlightServiceTest {

    @Mock
    private FlightRepository flightRepository;

    @InjectMocks
    private FlightService flightService;

    @Test
    void get_filterProvided_returnsMappedFlights() {
        SearchFilter filter = new SearchFilter();
        when(flightRepository.get(filter)).thenReturn(List.of(FlightTestData.scheduledFlight()));

        List<FlightDTO> result = flightService.get(filter);

        assertEquals(1, result.size());
        assertEquals(42, result.get(0).getId());
        assertEquals("A10", result.get(0).getGateCode());
        verify(flightRepository).get(filter);
    }

    @Test
    void get_flightMissing_returnsEmpty() {
        when(flightRepository.get(42)).thenReturn(null);

        Optional<FlightDTO> result = flightService.get(42);

        assertTrue(result.isEmpty());
        verify(flightRepository).get(42);
    }

    @Test
    void create_validDto_callsRepositoryAddAndReturnsCreatedFlight() {
        when(flightRepository.add(any(Flight.class))).thenAnswer(invocation -> {
            Flight flight = invocation.getArgument(0);
            flight.setID(42);
            return true;
        });

        FlightDTO result = flightService.create(FlightTestData.createDto());

        assertEquals(42, result.getId());
        assertEquals(1, result.getOriginId());
        assertEquals(2, result.getDestinationId());
        assertEquals(FlightStatus.SCHEDULED, result.getStatus());

        ArgumentCaptor<Flight> captor = ArgumentCaptor.forClass(Flight.class);
        verify(flightRepository).add(captor.capture());
        assertEquals("A10", captor.getValue().getGateCode());
        assertEquals(100, captor.getValue().getAircraftId());
    }

    @Test
    void create_repositoryRejectsFlight_throwsIllegalStateException() {
        when(flightRepository.add(any(Flight.class))).thenReturn(false);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> flightService.create(FlightTestData.createDto()));

        assertEquals("Failed to create flight", ex.getMessage());
        verify(flightRepository).add(any(Flight.class));
    }

    @Test
    void depart_flightMissing_returnsEmpty() {
        when(flightRepository.get(42)).thenReturn(null);

        Optional<FlightDTO> result = flightService.depart(42);

        assertTrue(result.isEmpty());
        verify(flightRepository).get(42);
        verify(flightRepository, never()).update(anyInt(), any(Flight.class));
    }

    @Test
    void depart_scheduledFlight_updatesFlightAndPersistsChanges() {
        Flight flight = FlightTestData.scheduledFlight();
        when(flightRepository.get(42)).thenReturn(flight);
        when(flightRepository.update(42, flight)).thenReturn(true);

        Optional<FlightDTO> result = flightService.depart(42);

        assertTrue(result.isPresent());
        assertEquals(FlightStatus.IN_PROGRESS, result.get().getStatus());
        assertNotNull(result.get().getActualDeparture());
        verify(flightRepository).update(42, flight);
    }

    @Test
    void delay_scheduledFlight_changesStatusAndPersistsChanges() {
        Flight flight = FlightTestData.scheduledFlight();
        when(flightRepository.get(42)).thenReturn(flight);
        when(flightRepository.update(42, flight)).thenReturn(true);

        Optional<FlightDTO> result = flightService.delay(42);

        assertTrue(result.isPresent());
        assertEquals(FlightStatus.DELAYED, result.get().getStatus());
        verify(flightRepository).update(42, flight);
    }

    @Test
    void complete_inProgressFlight_setsActualArrivalAndPersistsChanges() {
        Flight flight = FlightTestData.scheduledFlight();
        flight.depart(FlightTestData.SCHEDULED_DEPARTURE);
        when(flightRepository.get(42)).thenReturn(flight);
        when(flightRepository.update(42, flight)).thenReturn(true);

        Optional<FlightDTO> result = flightService.complete(42);

        assertTrue(result.isPresent());
        assertEquals(FlightStatus.COMPLETED, result.get().getStatus());
        assertNotNull(result.get().getActualArrival());
        verify(flightRepository).update(42, flight);
    }

    @Test
    void depart_repositoryUpdateFails_throwsIllegalStateException() {
        Flight flight = FlightTestData.scheduledFlight();
        when(flightRepository.get(42)).thenReturn(flight);
        when(flightRepository.update(42, flight)).thenReturn(false);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> flightService.depart(42));

        assertEquals("Failed to update flight", ex.getMessage());
    }

    @Test
    void cancel_inProgressFlight_throwsIllegalStateException() {
        Flight flight = FlightTestData.scheduledFlight();
        flight.depart(FlightTestData.SCHEDULED_DEPARTURE);
        when(flightRepository.get(42)).thenReturn(flight);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> flightService.cancel(42));

        assertTrue(ex.getMessage().contains("Operation not allowed"));
        verify(flightRepository, never()).update(anyInt(), any(Flight.class));
    }

    @Test
    void addCabinCrew_flightExists_addsCrewMembersAndPersistsChanges() {
        Flight flight = FlightTestData.scheduledFlight();
        when(flightRepository.get(42)).thenReturn(flight);
        when(flightRepository.update(42, flight)).thenReturn(true);

        Optional<FlightDTO> result = flightService.addCabinCrew(42, List.of(9));

        assertTrue(result.isPresent());
        assertEquals(List.of(103, 104, 9), result.get().getCabinCrewIds());
        verify(flightRepository).update(42, flight);
    }

    @Test
    void removeCabinCrew_flightExists_removesCrewMembersAndPersistsChanges() {
        Flight flight = FlightTestData.scheduledFlight();
        flight.addCabinCrew(9);
        when(flightRepository.get(42)).thenReturn(flight);
        when(flightRepository.update(42, flight)).thenReturn(true);

        Optional<FlightDTO> result = flightService.removeCabinCrew(42, List.of(9, 103, 104));

        assertTrue(result.isPresent());
        assertTrue(result.get().getCabinCrewIds().isEmpty());
        verify(flightRepository).update(42, flight);
    }

    @Test
    void reassignAircraft_flightExists_changesAircraftAndPersistsChanges() {
        Flight flight = FlightTestData.scheduledFlight();
        when(flightRepository.get(42)).thenReturn(flight);
        when(flightRepository.update(42, flight)).thenReturn(true);

        Optional<FlightDTO> result = flightService.reassignAircraft(42, 777);

        assertTrue(result.isPresent());
        assertEquals(777, result.get().getAircraftId());
        verify(flightRepository).update(42, flight);
    }

    @Test
    void setOrigin_flightExists_changesOriginAndPersistsChanges() {
        Flight flight = FlightTestData.scheduledFlight();
        when(flightRepository.get(42)).thenReturn(flight);
        when(flightRepository.update(42, flight)).thenReturn(true);

        Optional<FlightDTO> result = flightService.setOrigin(42, 99);

        assertTrue(result.isPresent());
        assertEquals(99, result.get().getOriginId());
        verify(flightRepository).update(42, flight);
    }

    @Test
    void setDestination_flightExists_changesDestinationAndPersistsChanges() {
        Flight flight = FlightTestData.scheduledFlight();
        when(flightRepository.get(42)).thenReturn(flight);
        when(flightRepository.update(42, flight)).thenReturn(true);

        Optional<FlightDTO> result = flightService.setDestination(42, 88);

        assertTrue(result.isPresent());
        assertEquals(88, result.get().getDestinationId());
        verify(flightRepository).update(42, flight);
    }

    @Test
    void setGateCode_flightExists_changesGateCodeAndPersistsChanges() {
        Flight flight = FlightTestData.scheduledFlight();
        when(flightRepository.get(42)).thenReturn(flight);
        when(flightRepository.update(42, flight)).thenReturn(true);

        Optional<FlightDTO> result = flightService.setGateCode(42, "B12");

        assertTrue(result.isPresent());
        assertEquals("B12", result.get().getGateCode());
        verify(flightRepository).update(42, flight);
    }

    @Test
    void delete_repositoryReturnsTrue_returnsTrue() {
        when(flightRepository.delete(42)).thenReturn(true);

        boolean result = flightService.delete(42);

        assertTrue(result);
        verify(flightRepository).delete(42);
    }
}
