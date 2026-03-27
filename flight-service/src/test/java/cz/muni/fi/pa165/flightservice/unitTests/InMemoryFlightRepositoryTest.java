package cz.muni.fi.pa165.flightservice.unitTests;

import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import cz.muni.fi.pa165.flightservice.infrastructure.InMemoryFlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author Vladimir Borek
 */
public class InMemoryFlightRepositoryTest {
    private InMemoryFlightRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryFlightRepository();

        repository.add(new Flight(
                FlightTestData.prague(1),
                FlightTestData.newYork(2),
                "A10",
                Instant.parse("2026-03-27T10:15:30Z"),
                Instant.parse("2026-03-27T12:45:30Z"),
                100
        ));

        repository.add(new Flight(
                FlightTestData.prague(3),
                FlightTestData.newYork(4),
                "B20",
                Instant.parse("2026-03-28T08:00:00Z"),
                Instant.parse("2026-03-28T11:00:00Z"),
                777
        ));
    }

    @Test
    void get_nullFilter_returnsAllFlights() {
        List<Flight> result = repository.get(null);

        assertEquals(2, result.size());
    }

    @Test
    void get_aircraftIdFilter_returnsMatchingFlights() {
        SearchFilter filter = new SearchFilter();
        filter.setAircraftID(777);

        List<Flight> result = repository.get(filter);

        assertEquals(1, result.size());
        assertEquals(777, result.get(0).getAircraftId());
    }

    @Test
    void get_originAndDestinationFilter_returnsMatchingFlights() {
        SearchFilter filter = new SearchFilter();
        filter.setOriginAirportID(1);
        filter.setDestinationAirportID(2);

        List<Flight> result = repository.get(filter);

        assertEquals(1, result.size());
        assertEquals("A10", result.get(0).getGateCode());
    }

    @Test
    void get_departureTimeFilter_returnsFlightsAfterGivenInstant() {
        SearchFilter filter = new SearchFilter();
        filter.setDepartureTime(Instant.parse("2026-03-27T09:00:00Z"));

        List<Flight> result = repository.get(filter);

        assertEquals(2, result.size());
    }

    @Test
    void get_arrivalTimeFilter_returnsFlightsBeforeGivenInstant() {
        SearchFilter filter = new SearchFilter();
        filter.setArrivalTime(Instant.parse("2026-03-27T13:00:00Z"));

        List<Flight> result = repository.get(filter);

        assertEquals(1, result.size());
        assertEquals("A10", result.get(0).getGateCode());
    }

    @Test
    void update_missingFlight_returnsFalse() {
        Flight missingFlight = new Flight(
                FlightTestData.prague(1),
                FlightTestData.newYork(2),
                "X1",
                Instant.parse("2026-03-29T10:00:00Z"),
                Instant.parse("2026-03-29T12:00:00Z"),
                111
        );

        boolean result = repository.update(999, missingFlight);

        assertFalse(result);
    }

    @Test
    void update_existingFlight_returnsTrue() {
        Flight updatedFlight = new Flight(
                FlightTestData.prague(10),
                FlightTestData.newYork(20),
                "C30",
                Instant.parse("2026-03-30T10:00:00Z"),
                Instant.parse("2026-03-30T13:00:00Z"),
                555
        );

        boolean result = repository.update(0, updatedFlight);

        assertTrue(result);
        assertEquals("C30", repository.get(0).getGateCode());
    }

    @Test
    void delete_existingFlight_removesFlight() {
        boolean deleted = repository.delete(0);

        assertTrue(deleted);
        assertNull(repository.get(0));
    }
}
