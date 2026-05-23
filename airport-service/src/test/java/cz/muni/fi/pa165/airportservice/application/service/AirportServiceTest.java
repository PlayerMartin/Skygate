package cz.muni.fi.pa165.airportservice.application.service;

import cz.muni.fi.pa165.airportservice.application.dto.AirportDistanceDto;
import cz.muni.fi.pa165.airportservice.application.dto.AirportDto;
import cz.muni.fi.pa165.airportservice.application.dto.AirportLocalTimeDto;
import cz.muni.fi.pa165.airportservice.application.dto.CreateAirportDto;
import cz.muni.fi.pa165.airportservice.application.dto.UpdateAirportDto;
import cz.muni.fi.pa165.airportservice.application.exception.AirportNotFoundException;
import cz.muni.fi.pa165.airportservice.application.messaging.AirportEventPublisher;
import cz.muni.fi.pa165.airportservice.domain.model.Airport;
import cz.muni.fi.pa165.airportservice.domain.repository.AirportRepository;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportCreatedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AirportServiceTest {

    private static final Airport BRQ = new Airport(
            1, "Czech Republic", "Brno", "BRQ",
            ZoneId.of("Europe/Prague"), 120, 340
    );
    private static final Airport VIE = new Airport(
            2, "Austria", "Vienna", "VIE",
            ZoneId.of("Europe/Vienna"), 180, 310
    );

    @Mock
    private AirportRepository airportRepository;

    @Mock
    private AirportEventPublisher publisher;

    @InjectMocks
    private AirportService airportService;

    @Test
    void create_validAirport_returnsCreatedDto() {
        when(airportRepository.create(any(Airport.class))).thenReturn(BRQ);

        AirportDto result = airportService.create(
                new CreateAirportDto("Czech Republic", "Brno", "BRQ", "Europe/Prague", 120, 340)
        );

        assertThat(result.id()).isEqualTo(1);
        assertThat(result.airportCode()).isEqualTo("BRQ");
        verify(airportRepository).create(any(Airport.class));
        verify(publisher).publishAirportCreated(argThat((AirportCreatedEvent event) ->
                event.id() == 1
                        && event.airportCode().equals("BRQ")
                        && event.city().equals("Brno")
                        && event.country().equals("Czech Republic")
        ));
    }

    @Test
    void getAll_airportsExist_returnsDtoList() {
        when(airportRepository.getAll()).thenReturn(List.of(BRQ, VIE));

        List<AirportDto> result = airportService.getAll();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).airportCode()).isEqualTo("BRQ");
        assertThat(result.get(1).airportCode()).isEqualTo("VIE");
    }

    @Test
    void getById_airportFound_returnsDto() {
        when(airportRepository.getById(1)).thenReturn(Optional.of(BRQ));

        AirportDto result = airportService.getById(1);

        assertThat(result.id()).isEqualTo(1);
        assertThat(result.city()).isEqualTo("Brno");
    }

    @Test
    void getById_airportNotFound_throwsIllegalArgument() {
        when(airportRepository.getById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> airportService.getById(99))
                .isInstanceOf(AirportNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void update_validAirport_returnsUpdatedDto() {
        when(airportRepository.getById(1)).thenReturn(Optional.of(BRQ));
        when(airportRepository.update(any(Integer.class), any(Airport.class))).thenReturn(BRQ);

        AirportDto result = airportService.update(1,
                new UpdateAirportDto(1, "Czech Republic", "Brno", "BRQ", "Europe/Prague", 120, 340)
        );

        assertThat(result.airportCode()).isEqualTo("BRQ");
        verify(airportRepository).update(any(Integer.class), any(Airport.class));
        verify(publisher).publishAirportUpdated(any());
    }

    @Test
    void delete_existingId_callsRepository() {
        airportService.delete(1);

        verify(airportRepository).delete(1);
    }

    @Test
    void getDistanceBetween_bothExist_returnsCorrectDistance() {
        when(airportRepository.getById(1)).thenReturn(Optional.of(BRQ));
        when(airportRepository.getById(2)).thenReturn(Optional.of(VIE));

        AirportDistanceDto result = airportService.getDistanceBetween(1, 2);

        assertThat(result.fromAirportId()).isEqualTo(1);
        assertThat(result.toAirportId()).isEqualTo(2);
        double expected = Math.hypot(120 - 180, 340 - 310);
        assertThat(result.distance()).isEqualTo(expected);
    }

    @Test
    void getDistanceBetween_fromNotFound_throwsIllegalArgument() {
        when(airportRepository.getById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> airportService.getDistanceBetween(99, 2))
                .isInstanceOf(AirportNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getDistanceBetween_toNotFound_throwsIllegalArgument() {
        when(airportRepository.getById(1)).thenReturn(Optional.of(BRQ));
        when(airportRepository.getById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> airportService.getDistanceBetween(1, 99))
                .isInstanceOf(AirportNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getLocalTime_airportFound_returnsLocalTimeWithCorrectTimezone() {
        when(airportRepository.getById(1)).thenReturn(Optional.of(BRQ));

        AirportLocalTimeDto result = airportService.getLocalTime(1);

        assertThat(result.airportId()).isEqualTo(1);
        assertThat(result.airportCode()).isEqualTo("BRQ");
        assertThat(result.timeZone()).isEqualTo("Europe/Prague");
        assertThat(result.localTime()).isNotBlank();
    }

    @Test
    void getLocalTime_airportNotFound_throwsIllegalArgument() {
        when(airportRepository.getById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> airportService.getLocalTime(99))
                .isInstanceOf(AirportNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void update_preservesWaitingPassengerCount() {
        BRQ.setWaitingPassengerCount(6);
        when(airportRepository.getById(1)).thenReturn(Optional.of(BRQ));
        when(airportRepository.update(any(Integer.class), any(Airport.class))).thenAnswer(invocation -> invocation.getArgument(1));

        AirportDto result = airportService.update(1,
                new UpdateAirportDto(1, "Czech Republic", "Brno", "BRQ", "Europe/Prague", 120, 340)
        );

        assertThat(result.waitingPassengerCount()).isEqualTo(6);
    }

    @Test
    void addWaitingPassengers_airportFound_increasesCountByRequestedAmount() {
        BRQ.setWaitingPassengerCount(5);
        when(airportRepository.getById(1)).thenReturn(Optional.of(BRQ));
        when(airportRepository.update(any(Integer.class), any(Airport.class))).thenAnswer(invocation -> invocation.getArgument(1));

        AirportDto result = airportService.addWaitingPassengers(1, 4);

        assertThat(result.waitingPassengerCount()).isEqualTo(9);
    }

    @Test
    void addWaitingPassengers_negativeAmount_throwsIllegalArgument() {
        assertThatThrownBy(() -> airportService.addWaitingPassengers(1, -1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Number of waiting passengers to add must not be negative");

        verify(airportRepository, never()).getById(1);
        verify(airportRepository, never()).update(any(Integer.class), any(Airport.class));
    }

    @Test
    void resetWaitingPassengers_airportFound_setsCountToZero() {
        BRQ.setWaitingPassengerCount(8);
        when(airportRepository.getById(1)).thenReturn(Optional.of(BRQ));
        when(airportRepository.update(any(Integer.class), any(Airport.class))).thenAnswer(invocation -> invocation.getArgument(1));

        AirportDto result = airportService.resetWaitingPassengers(1);

        assertThat(result.waitingPassengerCount()).isZero();
    }
}