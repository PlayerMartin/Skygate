package cz.muni.fi.pa165.flightservice.unitTests;

import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.utils.FlightStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 *
 * @author Vladimir Borek
 */

class FlightTest {

    @Test
    void constructor_arrivalBeforeDeparture_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new Flight(
                        FlightTestData.prague(1),
                        FlightTestData.newYork(2),
                        "A10",
                        FlightTestData.SCHEDULED_ARRIVAL,
                        FlightTestData.SCHEDULED_DEPARTURE,
                        100,
                        101,
                        102,
                        java.util.List.of()));

        assertEquals("Arrival must be after departure", ex.getMessage());
    }

    @Test
    void depart_scheduledFlight_setsActualDepartureAndChangesStatus() {
        Flight flight = FlightTestData.scheduledFlight();
        Instant departure = Instant.parse("2026-03-27T10:30:00Z");

        flight.depart(departure);

        assertEquals(FlightStatus.IN_PROGRESS, flight.getStatus());
        assertEquals(departure, flight.getActualDeparture());
    }

    @Test
    void delay_inProgressFlight_throwsIllegalStateException() {
        Flight flight = FlightTestData.scheduledFlight();
        flight.depart(Instant.parse("2026-03-27T10:20:00Z"));

        assertThrows(IllegalStateException.class, flight::delay);
    }

    @Test
    void cancel_delayedFlight_setsCancelledStatus() {
        Flight flight = FlightTestData.scheduledFlight();
        flight.delay();

        flight.cancel();

        assertEquals(FlightStatus.CANCELLED, flight.getStatus());
    }

    @Test
    void reassignAircraft_inProgressFlight_throwsIllegalStateException() {
        Flight flight = FlightTestData.scheduledFlight();
        flight.depart(Instant.parse("2026-03-27T10:20:00Z"));

        assertThrows(IllegalStateException.class, () -> flight.reassignAircraft(777));
    }

    @Test
    void addCabinCrew_duplicateCrewId_keepsOnlySingleEntry() {
        Flight flight = FlightTestData.scheduledFlight();

        flight.addCabinCrew(9);
        flight.addCabinCrew(9);

        assertEquals(List.of(103, 104, 9), flight.getCabinCrewIds());
    }

    @Test
    void localActualArrival_completedFlight_returnsDestinationZoneDateTime() {
        Flight flight = FlightTestData.scheduledFlight();
        Instant departure = Instant.parse("2026-03-27T10:20:00Z");
        Instant arrival = Instant.parse("2026-03-27T12:50:00Z");

        flight.depart(departure);
        flight.complete(arrival);

        ZonedDateTime expected = arrival.atZone(ZoneId.of("America/New_York"));
        assertEquals(expected, flight.localActualArrival());
    }

    @Test
    void setOrigin_scheduledFlight_changesOriginId() {
        Flight flight = FlightTestData.scheduledFlight();

        flight.setOrigin(99);

        assertEquals(99, flight.getOrigin().getId());
    }

    @Test
    void setGateCode_delayedFlight_changesGateCode() {
        Flight flight = FlightTestData.scheduledFlight();
        flight.delay();

        flight.setGateCode("B12");

        assertEquals("B12", flight.getGateCode());
    }
}
