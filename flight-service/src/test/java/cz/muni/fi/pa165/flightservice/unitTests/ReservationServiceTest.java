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
    void reserveResourcesFor_transientFlight_throwsIllegalArgumentException() {
        Flight flight = FlightTestData.newFlightWithoutId();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> reservationService.reserveResourcesFor(flight));

        assertThat(ex.getMessage()).contains("persisted");
        verifyNoInteractions(resourceUnavailabilityRepository);
    }

    @Test
    void reserveResourcesFor_noConflicts_replacesReservationRows() {
        Flight flight = FlightTestData.scheduledFlight();

        when(resourceUnavailabilityRepository.findOverlapping(any(), anyString(), any(), any(), eq(flight.getId())))
                .thenReturn(List.of());

        reservationService.reserveResourcesFor(flight);

        verify(resourceUnavailabilityRepository, times(7))
                .findOverlapping(any(), anyString(), any(), any(), eq(flight.getId()));
        verify(resourceUnavailabilityRepository).deleteBySourceFlightId(flight.getId());
        verify(resourceUnavailabilityRepository).saveAll(anyList());
    }

    @Test
    void reserveResourcesFor_overlappingAircraftTurnaround_throwsConflictAndDoesNotReplaceRows() {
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
                () -> reservationService.reserveResourcesFor(flight));

        assertThat(ex.getMessage()).contains("aircraft");
        assertThat(ex.getMessage()).contains("FLIGHT");
        verify(resourceUnavailabilityRepository, never()).deleteBySourceFlightId(anyInt());
        verify(resourceUnavailabilityRepository, never()).saveAll(anyList());
    }

    @Test
    void reserveResourcesFor_mandatoryRestConflict_throwsConflictAndDoesNotReplaceRows() {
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
                () -> reservationService.reserveResourcesFor(flight));

        assertThat(ex.getMessage()).contains("MANDATORY_REST");
        assertThat(ex.getMessage()).contains("employee 101");
        verify(resourceUnavailabilityRepository, never()).deleteBySourceFlightId(anyInt());
        verify(resourceUnavailabilityRepository, never()).saveAll(anyList());
    }

    @Test
    void reserveResourcesFor_shortScheduledFlight_savesRowsWithoutMandatoryRest() {
        Flight flight = FlightTestData.scheduledFlight();

        reservationService.reserveResourcesFor(flight);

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
                    assertThat(row.getStartsAt())
                            .isEqualTo(flight.getScheduledDeparture().minus(Duration.ofMinutes(30)));
                    assertThat(row.getEndsAt())
                            .isEqualTo(flight.getScheduledArrival().plus(Duration.ofMinutes(45)));
                });
    }

    @Test
    void reserveResourcesFor_longScheduledFlight_savesRowsWithMandatoryRest() {
        Flight flight = FlightTestData.longHaulFlight();

        reservationService.reserveResourcesFor(flight);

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
    void reserveResourcesFor_cancelledFlight_deletesRowsAndDoesNotSaveNewOnes() {
        Flight flight = FlightTestData.scheduledFlight();
        flight.cancel();

        reservationService.reserveResourcesFor(flight);

        verify(resourceUnavailabilityRepository).deleteBySourceFlightId(flight.getId());
        verify(resourceUnavailabilityRepository, never()).saveAll(anyList());
        verify(resourceUnavailabilityRepository, never()).findOverlapping(any(), anyString(), any(), any(), any());
    }

    @Test
    void reserveResourcesFor_completedFlight_deletesRowsAndDoesNotSaveNewOnes() {
        Flight flight = FlightTestData.scheduledFlight();
        flight.depart(flight.getScheduledDeparture(), 0);
        flight.complete(flight.getScheduledArrival());

        reservationService.reserveResourcesFor(flight);

        verify(resourceUnavailabilityRepository).deleteBySourceFlightId(flight.getId());
        verify(resourceUnavailabilityRepository, never()).saveAll(anyList());
        verify(resourceUnavailabilityRepository, never()).findOverlapping(any(), anyString(), any(), any(), any());
    }

    @Test
    void releaseResourcesForFlight_delegatesToRepository() {
        reservationService.releaseResourcesForFlight(42);

        verify(resourceUnavailabilityRepository).deleteBySourceFlightId(42);
    }
}