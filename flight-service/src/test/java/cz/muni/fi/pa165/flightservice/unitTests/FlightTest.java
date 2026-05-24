package cz.muni.fi.pa165.flightservice.unitTests;

import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.shared.enums.flight.FlightStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FlightTest {

    @Test
    void constructor_calculatesArrivalFromDistanceAndSpeed() {
        Flight flight = FlightTestData.scheduledFlight();

        assertEquals(FlightTestData.SCHEDULED_DEPARTURE, flight.getScheduledDeparture());
        assertEquals(FlightTestData.SCHEDULED_DEPARTURE.plusSeconds(20000), flight.getScheduledArrival());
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
    void setOrigin_scheduledFlight_changesOriginAndGate() {
        Flight flight = FlightTestData.scheduledFlight();

        flight.setOrigin(FlightTestData.prague(99), "B12");

        assertEquals(99, flight.getOrigin().getForeignId());
        assertEquals("B12", flight.getDepartureGateCode());
    }

    @Test
    void setDestination_scheduledFlight_changesDestinationAndGate() {
        Flight flight = FlightTestData.scheduledFlight();

        flight.setDestination(FlightTestData.newYork(88), "B20");

        assertEquals(88, flight.getDestination().getForeignId());
        assertEquals("B20", flight.getArrivalGateCode());
    }

    @Test
    void setDestination_recalculatesScheduledArrival() {
        Flight flight = FlightTestData.scheduledFlight();
        flight.reassignAircraft(FlightTestData.longRangeAircraft(777));

        flight.setDestination(FlightTestData.distantDestination(88), "B20");

        assertEquals(
                FlightTestData.SCHEDULED_DEPARTURE.plusSeconds(36000),
                flight.getScheduledArrival());
    }

    @Test
    void reassignAircraft_recalculatesScheduledArrival() {
        Flight flight = FlightTestData.scheduledFlight();

        flight.reassignAircraft(new Aircraft(777, 180, 6000, 500));

        assertEquals(
                FlightTestData.SCHEDULED_DEPARTURE.plusSeconds(36000),
                flight.getScheduledArrival());
    }

    @Test
    void setDestination_flightExceedsAircraftRange_throwsIllegalArgumentException() {
        Flight flight = FlightTestData.scheduledFlight();

        assertThrows(
                IllegalArgumentException.class,
                () -> flight.setDestination(FlightTestData.distantDestination(88), "B20"));
    }

    @Test
    void reassignAircraft_flightExceedsAircraftRange_throwsIllegalArgumentException() {
        Flight flight = FlightTestData.scheduledFlight();

        assertThrows(
                IllegalArgumentException.class,
                () -> flight.reassignAircraft(new Aircraft(777, 180, 3000, 900)));
    }
}