package cz.muni.fi.pa165.flightservice.unitTests;

import cz.muni.fi.pa165.flightservice.application.dto.FlightCreateDTO;
import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.application.mapper.FlightMapper;
import cz.muni.fi.pa165.flightservice.domain.model.*;
import cz.muni.fi.pa165.flightservice.presentation.rest.requests.CreateFlightRequest;
import cz.muni.fi.pa165.shared.enums.employee.Role;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public final class FlightTestData {
    public static final Instant SCHEDULED_DEPARTURE = Instant.parse("2026-03-27T10:15:30Z");

    private FlightTestData() {
    }

    private static Airport withGates(Airport airport, String... codes) {
        for (String code : codes) {
            airport.addGate(new Gate(Objects.hash(airport.getForeignId(), code), code, airport));
        }
        return airport;
    }

    public static Airport prague(int id) {
        return withGates(new Airport(0, id, 0, 0), "A10", "B20", "B12", "C12");
    }

    public static Airport newYork(int id) {
        return withGates(new Airport(0, id, 5000, 0), "A10", "B20", "B12", "C12");
    }

    public static Airport distantDestination(int id) {
        return withGates(new Airport(0, id, 9000, 0), "A10", "B20", "B12", "C12");
    }

    public static Aircraft aircraft(int id) {
        return new Aircraft(id, 180, 6000, 900);
    }

    public static Aircraft longRangeAircraft(int id) {
        return new Aircraft(id, 250, 12000, 900);
    }

    public static Employee captain(int id) {
        return new Employee(id, Role.PILOT);
    }

    public static Employee coPilot(int id) {
        return new Employee(id, Role.PILOT);
    }

    public static Employee flightAttendant(int id) {
        return new Employee(id, Role.FLIGHT_ATTENDANT);
    }

    public static Flight scheduledFlight() {
        Flight flight = new Flight(
                prague(1),
                newYork(2),
                "A10",
                "B20",
                SCHEDULED_DEPARTURE,
                aircraft(100),
                captain(101),
                coPilot(102),
                List.of(flightAttendant(103), flightAttendant(104)));
        setId(flight, 42);
        return flight;
    }

    public static Flight longHaulFlight() {
        Flight flight = new Flight(
                prague(1),
                distantDestination(2),
                "A10",
                "B20",
                SCHEDULED_DEPARTURE,
                longRangeAircraft(100),
                captain(101),
                coPilot(102),
                List.of(flightAttendant(103), flightAttendant(104)));
        setId(flight, 43);
        return flight;
    }

    private static void setId(Object entity, int id) {
        try {
            Class<?> clazz = entity.getClass();
            java.lang.reflect.Field field = null;
            while (clazz != null && field == null) {
                try {
                    field = clazz.getDeclaredField("id");
                } catch (NoSuchFieldException e) {
                    clazz = clazz.getSuperclass();
                }
            }
            if (field == null) {
                throw new NoSuchFieldException(
                        "Field 'id' not found in class hierarchy of " + entity.getClass().getName());
            }
            field.setAccessible(true);
            field.set(entity, id);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set ID via reflection", e);
        }
    }

    public static FlightCreateDTO createDto() {
        return new FlightCreateDTO(
                1,
                2,
                "A10",
                "B20",
                SCHEDULED_DEPARTURE,
                100,
                101,
                102,
                List.of(103, 104));
    }

    public static CreateFlightRequest createRequest() {
        return new CreateFlightRequest(
                1,
                2,
                "A10",
                "B20",
                SCHEDULED_DEPARTURE,
                100,
                101,
                102,
                List.of(103, 104));
    }

    public static FlightDTO dto() {
        return FlightMapper.toDto(scheduledFlight());
    }

    static Flight newFlightWithoutId() {
        return Flight.builder()
                .origin(prague(1))
                .destination(newYork(2))
                .departureGateCode("A10")
                .arrivalGateCode("B20")
                .scheduledDeparture(SCHEDULED_DEPARTURE)
                .aircraft(aircraft(100))
                .withCrew(captain(101), coPilot(102), List.of(flightAttendant(103), flightAttendant(104)))
                .build();
    }
}