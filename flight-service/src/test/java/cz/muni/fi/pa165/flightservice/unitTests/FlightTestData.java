package cz.muni.fi.pa165.flightservice.unitTests;

import cz.muni.fi.pa165.flightservice.application.dto.FlightCreateDTO;
import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.application.mapper.FlightMapper;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;

import java.time.Instant;
import java.time.ZoneId;

/**
 *
 * @author Vladimir Borek
 */
public final class FlightTestData {
    public static final Instant SCHEDULED_DEPARTURE = Instant.parse("2026-03-27T10:15:30Z");
    public static final Instant SCHEDULED_ARRIVAL = Instant.parse("2026-03-27T12:45:30Z");

    private FlightTestData() {
    }

    public static Airport prague(int id) {
        return new Airport(id, "PRG", "Vaclav Havel Airport Prague", "Prague", "Czech Republic",
                ZoneId.of("Europe/Prague"));
    }

    public static Airport newYork(int id) {
        return new Airport(id, "JFK", "John F. Kennedy International Airport", "New York", "United States",
                ZoneId.of("America/New_York"));
    }

    public static Flight scheduledFlight() {
        Flight flight = new Flight(
                prague(1),
                newYork(2),
                "A10",
                SCHEDULED_DEPARTURE,
                SCHEDULED_ARRIVAL,
                100,
                101,
                102,
                new java.util.ArrayList<>(java.util.List.of(103, 104)));
        flight.setID(42);
        return flight;
    }

    public static FlightCreateDTO createDto() {
        return new FlightCreateDTO(
                1,
                2,
                "A10",
                SCHEDULED_DEPARTURE,
                SCHEDULED_ARRIVAL,
                100,
                101,
                102,
                java.util.List.of(103, 104));
    }

    public static FlightDTO dto() {
        return FlightMapper.toDto(scheduledFlight());
    }
}
