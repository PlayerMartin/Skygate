package cz.muni.fi.pa165.flightservice.unitTests;

import cz.muni.fi.pa165.flightservice.application.dto.FlightCreateDTO;
import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.application.mapper.FlightMapper;
import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.presentation.rest.requests.CreateFlightRequest;
import cz.muni.fi.pa165.shared.enums.employee.Role;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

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
        return new Airport(0, id, "PRG", "Vaclav Havel Airport Prague", "Prague", "Czech Republic",
                ZoneId.of("Europe/Prague"));
    }

    public static Airport newYork(int id) {
        return new NewYorkWithId(id);
    }

    public static Aircraft aircraft(int id) {
        return new Aircraft(id, "OK-123", "Boeing 737", 180, 10, 10);
    }

    public static Employee captain(int id) {
        return new Employee(id, "John", "Doe", Role.PILOT);
    }

    public static Employee coPilot(int id) {
        return new Employee(id, "Jane", "Smith", Role.PILOT);
    }

    public static Employee flightAttendant(int id) {
        return new Employee(id, "Alice", "Brown", Role.FLIGHT_ATTENDANT);
    }

    public static Flight scheduledFlight() {
        Flight flight = new Flight(
                prague(1),
                newYork(2),
                "A10",
                SCHEDULED_DEPARTURE,
                SCHEDULED_ARRIVAL,
                aircraft(100),
                captain(101),
                coPilot(102),
                List.of(flightAttendant(103), flightAttendant(104)));
        setId(flight, 42);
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
                SCHEDULED_DEPARTURE,
                SCHEDULED_ARRIVAL,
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
                SCHEDULED_DEPARTURE,
                SCHEDULED_ARRIVAL,
                100,
                101,
                102,
                List.of(103, 104));
    }

    public static FlightDTO dto() {
        return FlightMapper.toDto(scheduledFlight());
    }

    private static class NewYorkWithId extends Airport {
        public NewYorkWithId(int id) {
            super(0, id, "JFK", "John F. Kennedy International Airport", "New York", "United States",
                    ZoneId.of("America/New_York"));
        }
    }
}
