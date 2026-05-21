package cz.muni.fi.pa165.flightservice.unitTests;

import cz.muni.fi.pa165.flightservice.application.dto.FlightCreateDTO;
import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.application.facade.FlightFacade;
import cz.muni.fi.pa165.flightservice.application.service.FlightService;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FlightFacadeTest {

    @Mock
    private FlightService flightService;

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
    }

    @Test
    void get_idProvided_delegatesToService() {
        FlightDTO expected = FlightTestData.dto();
        when(flightService.get(42)).thenReturn(Optional.of(expected));

        Optional<FlightDTO> result = flightFacade.get(42);

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        verify(flightService).get(42);
    }

    @Test
    void create_validDto_delegatesToService() {
        FlightCreateDTO createDto = FlightTestData.createDto();
        FlightDTO expected = FlightTestData.dto();
        when(flightService.create(createDto)).thenReturn(expected);

        FlightDTO result = flightFacade.create(createDto);

        assertSame(expected, result);
        verify(flightService).create(createDto);
    }

    @Test
    void depart_idProvided_delegatesToService() {
        FlightDTO expected = FlightTestData.dto();
        when(flightService.depart(42, 0)).thenReturn(Optional.of(expected));

        Optional<FlightDTO> result = flightFacade.depart(42, 0);

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        verify(flightService).depart(42, 0);
    }

    @Test
    void delay_idProvided_delegatesToService() {
        FlightDTO expected = FlightTestData.dto();
        when(flightService.delay(42)).thenReturn(Optional.of(expected));

        Optional<FlightDTO> result = flightFacade.delay(42);

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        verify(flightService).delay(42);
    }

    @Test
    void complete_idProvided_delegatesToService() {
        FlightDTO expected = FlightTestData.dto();
        when(flightService.complete(42)).thenReturn(Optional.of(expected));

        Optional<FlightDTO> result = flightFacade.complete(42);

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        verify(flightService).complete(42);
    }

    @Test
    void cancel_idProvided_delegatesToService() {
        FlightDTO expected = FlightTestData.dto();
        when(flightService.cancel(42)).thenReturn(Optional.of(expected));

        Optional<FlightDTO> result = flightFacade.cancel(42);

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        verify(flightService).cancel(42);
    }

    @Test
    void addCabinCrew_idsProvided_delegatesToService() {
        List<Integer> employeeIds = List.of(9, 10);
        FlightDTO expected = FlightTestData.dto();
        when(flightService.addCabinCrew(42, employeeIds)).thenReturn(Optional.of(expected));

        Optional<FlightDTO> result = flightFacade.addCabinCrew(42, employeeIds);

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        verify(flightService).addCabinCrew(42, employeeIds);
    }

    @Test
    void removeCabinCrew_idsProvided_delegatesToService() {
        List<Integer> employeeIds = List.of(9, 10);
        FlightDTO expected = FlightTestData.dto();
        when(flightService.removeCabinCrew(42, employeeIds)).thenReturn(Optional.of(expected));

        Optional<FlightDTO> result = flightFacade.removeCabinCrew(42, employeeIds);

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        verify(flightService).removeCabinCrew(42, employeeIds);
    }

    @Test
    void reassignAircraft_idsProvided_delegatesToService() {
        FlightDTO expected = FlightTestData.dto();
        when(flightService.reassignAircraft(42, 777)).thenReturn(Optional.of(expected));

        Optional<FlightDTO> result = flightFacade.reassignAircraft(42, 777);

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        verify(flightService).reassignAircraft(42, 777);
    }

    @Test
    void setOrigin_idsProvided_delegatesToService() {
        FlightDTO expected = FlightTestData.dto();
        when(flightService.setOrigin(42, 1)).thenReturn(Optional.of(expected));

        Optional<FlightDTO> result = flightFacade.setOrigin(42, 1);

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        verify(flightService).setOrigin(42, 1);
    }

    @Test
    void setDestination_idsProvided_delegatesToService() {
        FlightDTO expected = FlightTestData.dto();
        when(flightService.setDestination(42, 2)).thenReturn(Optional.of(expected));

        Optional<FlightDTO> result = flightFacade.setDestination(42, 2);

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        verify(flightService).setDestination(42, 2);
    }

    @Test
    void setDepartureGateCode_valueProvided_delegatesToService() {
        FlightDTO expected = FlightTestData.dto();
        when(flightService.setDepartureGateCode(42, "B12")).thenReturn(Optional.of(expected));

        Optional<FlightDTO> result = flightFacade.setDepartureGateCode(42, "B12");

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        verify(flightService).setDepartureGateCode(42, "B12");
    }

    @Test
    void setArrivalGateCode_valueProvided_delegatesToService() {
        FlightDTO expected = FlightTestData.dto();
        when(flightService.setArrivalGateCode(42, "C12")).thenReturn(Optional.of(expected));

        Optional<FlightDTO> result = flightFacade.setArrivalGateCode(42, "C12");

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        verify(flightService).setArrivalGateCode(42, "C12");
    }

    @Test
    void delete_existingFlight_delegatesToService() {
        when(flightService.delete(42)).thenReturn(true);

        boolean result = flightFacade.delete(42);

        assertTrue(result);
        verify(flightService).delete(42);
    }
}
