package cz.muni.fi.pa165.flightservice.unitTests;

import cz.muni.fi.pa165.flightservice.application.exception.FlightReservationConflictException;
import cz.muni.fi.pa165.flightservice.application.service.ReservationService;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.model.ResourceType;
import cz.muni.fi.pa165.flightservice.domain.model.ResourceUnavailability;
import cz.muni.fi.pa165.flightservice.domain.model.ResourceUnavailabilityReason;
import cz.muni.fi.pa165.flightservice.domain.repository.ResourceUnavailabilityRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {
    @Mock
    private ResourceUnavailabilityRepository resourceUnavailabilityRepository;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void validateReservationAvailability_noConflicts_passes() {
        Flight flight = FlightTestData.scheduledFlight();

        when(resourceUnavailabilityRepository.findOverlapping(any(), anyString(), any(), any(), eq(flight.getId())))
                .thenReturn(List.of());

        reservationService.validateReservationAvailability(flight);

        verify(resourceUnavailabilityRepository, times(7))
                .findOverlapping(any(), anyString(), any(), any(), eq(flight.getId()));
    }

    @Test
    void validateReservationAvailability_overlappingAircraftTurnaround_throwsConflict() {
        Flight flight = FlightTestData.scheduledFlight();
        ResourceUnavailability aircraftTurnaround = new ResourceUnavailability(
                ResourceType.AIRCRAFT,
                String.valueOf(flight.getAircraft().getForeignId()),
                flight.getScheduledDeparture().minus(Duration.ofMinutes(30)),
                flight.getScheduledArrival().plus(Duration.ofMinutes(45)),
                ResourceUnavailabilityReason.FLIGHT,
                99);

        when(resourceUnavailabilityRepository.findOverlapping(
                any(),
                anyString(),
                any(),
                any(),
                eq(flight.getId())))
                .thenAnswer(invocation -> {
                    ResourceType resourceType = invocation.getArgument(0);
                    String resourceId = invocation.getArgument(1);

                    if (resourceType == ResourceType.AIRCRAFT
                            && resourceId.equals(String.valueOf(flight.getAircraft().getForeignId()))) {
                        return List.of(aircraftTurnaround);
                    }

                    return List.of();
                });

        FlightReservationConflictException ex = assertThrows(
                FlightReservationConflictException.class,
                () -> reservationService.validateReservationAvailability(flight));

        assertThat(ex.getMessage()).contains("aircraft");
        assertThat(ex.getMessage()).contains("FLIGHT");
    }

    @Test
    void validateReservationAvailability_mandatoryRestConflict_throwsConflict() {
        Flight flight = FlightTestData.scheduledFlight();
        ResourceUnavailability mandatoryRest = new ResourceUnavailability(
                ResourceType.EMPLOYEE,
                "101",
                flight.getScheduledDeparture().minus(Duration.ofHours(1)),
                flight.getScheduledDeparture().plus(Duration.ofHours(11)),
                ResourceUnavailabilityReason.MANDATORY_REST,
                99);

        when(resourceUnavailabilityRepository.findOverlapping(
                any(),
                anyString(),
                any(),
                any(),
                eq(flight.getId())))
                .thenAnswer(invocation -> {
                    ResourceType resourceType = invocation.getArgument(0);
                    String resourceId = invocation.getArgument(1);

                    if (resourceType == ResourceType.EMPLOYEE && "101".equals(resourceId)) {
                        return List.of(mandatoryRest);
                    }

                    return List.of();
                });

        FlightReservationConflictException ex = assertThrows(
                FlightReservationConflictException.class,
                () -> reservationService.validateReservationAvailability(flight));

        assertThat(ex.getMessage()).contains("MANDATORY_REST");
        assertThat(ex.getMessage()).contains("employee 101");
    }

    @Test
    void syncReservationsForFlight_shortScheduledFlight_replacesRowsWithoutMandatoryRest() {
        Flight flight = FlightTestData.scheduledFlight();

        when(resourceUnavailabilityRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        reservationService.syncReservationsForFlight(flight);

        ArgumentCaptor<List<ResourceUnavailability>> captor = ArgumentCaptor.forClass(List.class);

        verify(resourceUnavailabilityRepository).deleteBySourceFlightId(flight.getId());
        verify(resourceUnavailabilityRepository).saveAll(captor.capture());

        List<ResourceUnavailability> rows = captor.getValue();

        assertThat(rows).hasSize(7);
        assertThat(rows)
                .filteredOn(row -> row.getReason() == ResourceUnavailabilityReason.FLIGHT)
                .hasSize(7);
        assertThat(rows)
                .filteredOn(row -> row.getReason() == ResourceUnavailabilityReason.MANDATORY_REST)
                .isEmpty();

        assertThat(rows)
                .filteredOn(row -> row.getResourceType() == ResourceType.AIRCRAFT)
                .singleElement()
                .satisfies(row -> {
                    assertThat(row.getStartsAt()).isEqualTo(flight.getScheduledDeparture().minus(Duration.ofMinutes(30)));
                    assertThat(row.getEndsAt()).isEqualTo(flight.getScheduledArrival().plus(Duration.ofMinutes(45)));
                });
    }

    @Test
    void syncReservationsForFlight_longScheduledFlight_replacesRowsWithMandatoryRest() {
        Flight flight = FlightTestData.longHaulFlight();

        when(resourceUnavailabilityRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        reservationService.syncReservationsForFlight(flight);

        ArgumentCaptor<List<ResourceUnavailability>> captor = ArgumentCaptor.forClass(List.class);

        verify(resourceUnavailabilityRepository).deleteBySourceFlightId(flight.getId());
        verify(resourceUnavailabilityRepository).saveAll(captor.capture());

        List<ResourceUnavailability> rows = captor.getValue();

        assertThat(rows).hasSize(11);
        assertThat(rows)
                .filteredOn(row -> row.getReason() == ResourceUnavailabilityReason.FLIGHT)
                .hasSize(7);
        assertThat(rows)
                .filteredOn(row -> row.getReason() == ResourceUnavailabilityReason.MANDATORY_REST)
                .hasSize(4);
        assertThat(rows)
                .filteredOn(row -> row.getResourceType() == ResourceType.EMPLOYEE)
                .extracting(ResourceUnavailability::getResourceId)
                .contains("101", "102", "103", "104");
    }

    @Test
    void syncReservationsForFlight_cancelledFlight_deletesRowsAndDoesNotSaveNewOnes() {
        Flight flight = FlightTestData.scheduledFlight();
        flight.cancel();

        reservationService.syncReservationsForFlight(flight);

        verify(resourceUnavailabilityRepository).deleteBySourceFlightId(flight.getId());
        verify(resourceUnavailabilityRepository, never()).saveAll(anyList());
    }

    @Test
    void syncReservationsForFlight_completedFlight_deletesRowsAndDoesNotSaveNewOnes() {
        Flight flight = FlightTestData.scheduledFlight();
        flight.depart(flight.getScheduledDeparture(), 0);
        flight.complete(flight.getScheduledArrival());

        reservationService.syncReservationsForFlight(flight);

        verify(resourceUnavailabilityRepository).deleteBySourceFlightId(flight.getId());
        verify(resourceUnavailabilityRepository, never()).saveAll(anyList());
    }

    @Test
    void deleteResourceUnavailability_delegatesToRepository() {
        reservationService.deleteResourceUnavailability(42);

        verify(resourceUnavailabilityRepository).deleteBySourceFlightId(42);
    }
}