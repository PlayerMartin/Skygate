package cz.muni.fi.pa165.flightservice.unitTests;

import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.shared.enums.flight.FlightStatus;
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
                        FlightTestData.aircraft(100),
                        FlightTestData.captain(101),
                        FlightTestData.coPilot(102),
                        List.of(FlightTestData.flightAttendant(103))));

        assertEquals("Arrival must be after departure", ex.getMessage());
    }

    @Test
    void depart_scheduledFlight_setsActualDepartureAndChangesStatus() {
        Flight flight = FlightTestData.scheduledFlight();
        Instant departure = Instant.parse("2026-03-27T10:30:00Z");

        flight.depart(departure, 0);

        assertEquals(FlightStatus.IN_PROGRESS, flight.getStatus());
        assertEquals(departure, flight.getActualDeparture());
    }

    @Test
    void delay_inProgressFlight_throwsIllegalStateException() {
        Flight flight = FlightTestData.scheduledFlight();
        flight.depart(Instant.parse("2026-03-27T10:20:00Z"), 0);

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
        flight.depart(Instant.parse("2026-03-27T10:20:00Z"), 0);

        assertThrows(IllegalStateException.class, () -> flight.reassignAircraft(FlightTestData.aircraft(777)));
    }

    @Test
    void addCabinCrew_duplicateCrewMember_keepsOnlySingleEntry() {
        Flight flight = FlightTestData.scheduledFlight();
        Employee emp9 = FlightTestData.flightAttendant(9);

        flight.addCabinCrew(emp9);
        flight.addCabinCrew(emp9);

        assertEquals(3, flight.getCabinCrew().size());
        assertEquals(9, flight.getCabinCrew().get(2).getForeignId());
    }

    @Test
    void localActualArrival_completedFlight_returnsDestinationZoneDateTime() {
        Flight flight = FlightTestData.scheduledFlight();
        Instant departure = Instant.parse("2026-03-27T10:20:00Z");
        Instant arrival = Instant.parse("2026-03-27T12:50:00Z");

        flight.depart(departure, 0);
        flight.complete(arrival);

        ZonedDateTime expected = arrival.atZone(ZoneId.of("America/New_York"));
        assertEquals(expected, flight.localActualArrival());
    }

    @Test
    void setOrigin_scheduledFlight_changesOrigin() {
        Flight flight = FlightTestData.scheduledFlight();

        flight.setOrigin(FlightTestData.prague(99));

        assertEquals(99, flight.getOrigin().getForeignId());
    }

    @Test
    void setGateCode_delayedFlight_changesGateCode() {
        Flight flight = FlightTestData.scheduledFlight();
        flight.delay();

        flight.setGateCode("B12");

        assertEquals("B12", flight.getGateCode());
    }
}
