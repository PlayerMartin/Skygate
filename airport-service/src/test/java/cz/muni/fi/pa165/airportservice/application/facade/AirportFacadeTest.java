package cz.muni.fi.pa165.airportservice.application.facade;

import cz.muni.fi.pa165.airportservice.application.dto.AirportDistanceDto;
import cz.muni.fi.pa165.airportservice.application.dto.AirportDto;
import cz.muni.fi.pa165.airportservice.application.dto.AirportLocalTimeDto;
import cz.muni.fi.pa165.airportservice.application.dto.CreateAirportDto;
import cz.muni.fi.pa165.airportservice.application.dto.UpdateAirportDto;
import cz.muni.fi.pa165.airportservice.application.service.AirportService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AirportFacadeTest {

    @Mock
    private AirportService airportService;

    @InjectMocks
    private AirportFacade airportFacade;

    private static final AirportDto BRQ_DTO = new AirportDto(
            1, "Czech Republic", "Brno", "BRQ", "Europe/Prague", 120, 340, 4
    );
    private static final CreateAirportDto CREATE_BRQ_DTO = new CreateAirportDto(
            "Czech Republic", "Brno", "BRQ", "Europe/Prague", 120, 340
    );
    private static final UpdateAirportDto UPDATE_BRQ_DTO = new UpdateAirportDto(
            1, "Czech Republic", "Brno", "BRQ", "Europe/Prague", 120, 340
    );

    @Test
    void create_validDto_delegatesToService() {
        when(airportService.create(CREATE_BRQ_DTO)).thenReturn(BRQ_DTO);

        AirportDto result = airportFacade.create(CREATE_BRQ_DTO);

        assertThat(result).isEqualTo(BRQ_DTO);
        verify(airportService).create(CREATE_BRQ_DTO);
    }

    @Test
    void update_validDto_delegatesToService() {
        when(airportService.update(1, UPDATE_BRQ_DTO)).thenReturn(BRQ_DTO);

        AirportDto result = airportFacade.update(1, UPDATE_BRQ_DTO);

        assertThat(result).isEqualTo(BRQ_DTO);
        verify(airportService).update(1, UPDATE_BRQ_DTO);
    }

    @Test
    void delete_existingId_delegatesToService() {
        airportFacade.delete(1);

        verify(airportService).delete(1);
    }

    @Test
    void getAll_delegatesToService() {
        when(airportService.getAll()).thenReturn(List.of(BRQ_DTO));

        List<AirportDto> result = airportFacade.getAll();

        assertThat(result).containsExactly(BRQ_DTO);
        verify(airportService).getAll();
    }

    @Test
    void getById_delegatesToService() {
        when(airportService.getById(1)).thenReturn(BRQ_DTO);

        AirportDto result = airportFacade.getById(1);

        assertThat(result).isEqualTo(BRQ_DTO);
        verify(airportService).getById(1);
    }

    @Test
    void getDistanceBetween_delegatesToService() {
        AirportDistanceDto distanceDto = new AirportDistanceDto(1, 2, 67.08);
        when(airportService.getDistanceBetween(1, 2)).thenReturn(distanceDto);

        AirportDistanceDto result = airportFacade.getDistanceBetween(1, 2);

        assertThat(result).isEqualTo(distanceDto);
        verify(airportService).getDistanceBetween(1, 2);
    }

    @Test
    void getLocalTime_delegatesToService() {
        AirportLocalTimeDto localTimeDto = new AirportLocalTimeDto(1, "BRQ", "Europe/Prague", "2026-03-27T12:00:00+01:00");
        when(airportService.getLocalTime(1)).thenReturn(localTimeDto);

        AirportLocalTimeDto result = airportFacade.getLocalTime(1);

        assertThat(result).isEqualTo(localTimeDto);
        verify(airportService).getLocalTime(1);
    }

    @Test
    void addRandomWaitingPassengers_delegatesToService() {
        when(airportService.addRandomWaitingPassengers(1)).thenReturn(BRQ_DTO);

        AirportDto result = airportFacade.addRandomWaitingPassengers(1);

        assertThat(result).isEqualTo(BRQ_DTO);
        verify(airportService).addRandomWaitingPassengers(1);
    }

    @Test
    void resetWaitingPassengers_delegatesToService() {
        when(airportService.resetWaitingPassengers(1)).thenReturn(BRQ_DTO);

        AirportDto result = airportFacade.resetWaitingPassengers(1);

        assertThat(result).isEqualTo(BRQ_DTO);
        verify(airportService).resetWaitingPassengers(1);
    }
}
