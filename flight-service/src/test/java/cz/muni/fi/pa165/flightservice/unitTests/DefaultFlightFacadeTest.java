package cz.muni.fi.pa165.flightservice.unitTests;

import cz.muni.fi.pa165.flightservice.application.dto.FlightCreateDTO;
import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.application.facade.DefaultFlightFacade;
import cz.muni.fi.pa165.flightservice.application.service.FlightService;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultFlightFacadeTest {

    @Mock
    private FlightService flightService;

    @InjectMocks
    private DefaultFlightFacade flightFacade;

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
        when(flightService.get(42)).thenReturn(expected);

        FlightDTO result = flightFacade.get(42);

        assertSame(expected, result);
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
        when(flightService.depart(42)).thenReturn(expected);

        FlightDTO result = flightFacade.depart(42);

        assertSame(expected, result);
        verify(flightService).depart(42);
    }

    @Test
    void delay_idProvided_delegatesToService() {
        FlightDTO expected = FlightTestData.dto();
        when(flightService.delay(42)).thenReturn(expected);

        FlightDTO result = flightFacade.delay(42);

        assertSame(expected, result);
        verify(flightService).delay(42);
    }

    @Test
    void complete_idProvided_delegatesToService() {
        FlightDTO expected = FlightTestData.dto();
        when(flightService.complete(42)).thenReturn(expected);

        FlightDTO result = flightFacade.complete(42);

        assertSame(expected, result);
        verify(flightService).complete(42);
    }

    @Test
    void cancel_idProvided_delegatesToService() {
        FlightDTO expected = FlightTestData.dto();
        when(flightService.cancel(42)).thenReturn(expected);

        FlightDTO result = flightFacade.cancel(42);

        assertSame(expected, result);
        verify(flightService).cancel(42);
    }

    @Test
    void addEmployees_idsProvided_delegatesToService() {
        List<Integer> employeeIds = List.of(9, 10);
        FlightDTO expected = FlightTestData.dto();
        when(flightService.addEmployees(42, employeeIds)).thenReturn(expected);

        FlightDTO result = flightFacade.addEmployees(42, employeeIds);

        assertSame(expected, result);
        verify(flightService).addEmployees(42, employeeIds);
    }

    @Test
    void removeEmployees_idsProvided_delegatesToService() {
        List<Integer> employeeIds = List.of(9, 10);
        FlightDTO expected = FlightTestData.dto();
        when(flightService.removeEmployees(42, employeeIds)).thenReturn(expected);

        FlightDTO result = flightFacade.removeEmployees(42, employeeIds);

        assertSame(expected, result);
        verify(flightService).removeEmployees(42, employeeIds);
    }

    @Test
    void reassignAircraft_idsProvided_delegatesToService() {
        FlightDTO expected = FlightTestData.dto();
        when(flightService.reassignAircraft(42, 777)).thenReturn(expected);

        FlightDTO result = flightFacade.reassignAircraft(42, 777);

        assertSame(expected, result);
        verify(flightService).reassignAircraft(42, 777);
    }

    @Test
    void setOrigin_idsProvided_delegatesToService() {
        FlightDTO expected = FlightTestData.dto();
        when(flightService.setOrigin(42, 1)).thenReturn(expected);

        FlightDTO result = flightFacade.setOrigin(42, 1);

        assertSame(expected, result);
        verify(flightService).setOrigin(42, 1);
    }

    @Test
    void setDestination_idsProvided_delegatesToService() {
        FlightDTO expected = FlightTestData.dto();
        when(flightService.setDestination(42, 2)).thenReturn(expected);

        FlightDTO result = flightFacade.setDestination(42, 2);

        assertSame(expected, result);
        verify(flightService).setDestination(42, 2);
    }

    @Test
    void setGateCode_valueProvided_delegatesToService() {
        FlightDTO expected = FlightTestData.dto();
        when(flightService.setGateCode(42, "B12")).thenReturn(expected);

        FlightDTO result = flightFacade.setGateCode(42, "B12");

        assertSame(expected, result);
        verify(flightService).setGateCode(42, "B12");
    }

    @Test
    void delete_existingFlight_delegatesToService() {
        when(flightService.delete(42)).thenReturn(true);

        boolean result = flightFacade.delete(42);

        assertTrue(result);
        verify(flightService).delete(42);
    }
}
