package cz.muni.fi.pa165.flightservice.infrastructure;

import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.infrastructure.aircraft.AircraftJpaRepository;
import cz.muni.fi.pa165.flightservice.infrastructure.airport.AirportJpaRepository;
import cz.muni.fi.pa165.flightservice.infrastructure.employee.EmployeeJpaRepository;
import cz.muni.fi.pa165.flightservice.infrastructure.flight.FlightJpaRepository;
import cz.muni.fi.pa165.shared.enums.employee.Role;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Configuration
public class FlightDataInitializer {

    @Bean
    ApplicationRunner flightSeedDataLoader(
            AircraftJpaRepository aircraftJpaRepository,
            AirportJpaRepository airportJpaRepository,
            EmployeeJpaRepository employeeJpaRepository,
            FlightJpaRepository flightJpaRepository) {
        return args -> {
            if (flightJpaRepository.count() > 0) {
                return;
            }

            Airport prg = airportJpaRepository
                    .save(new Airport(0, 1, "PRG", "Václav Havel Airport Prague", "Prague",
                            "Czech Republic", ZoneId.of("Europe/Prague")));
            Airport lhr = airportJpaRepository
                    .save(new Airport(0, 2, "LHR", "London Heathrow Airport", "London",
                            "United Kingdom", ZoneId.of("Europe/London")));

            Aircraft a320 = aircraftJpaRepository.save(new Aircraft(1, "OK-ABC", "Airbus A320", 180, 10, 10));
            Aircraft b737 = aircraftJpaRepository.save(new Aircraft(2, "OK-DEF", "Boeing 737", 160, 10, 10));

            Employee captain1 = employeeJpaRepository
                    .save(new Employee(1, "John", "Doe", Role.PILOT));
            Employee captain2 = employeeJpaRepository
                    .save(new Employee(2, "Jane", "Smith", Role.PILOT));
            Employee coPilot1 = employeeJpaRepository
                    .save(new Employee(3, "Robert", "Brown", Role.PILOT));
            Employee coPilot2 = employeeJpaRepository
                    .save(new Employee(4, "Alice", "White", Role.PILOT));
            Employee crew1 = employeeJpaRepository
                    .save(new Employee(5, "Charlie", "Green", Role.FLIGHT_ATTENDANT));
            Employee crew2 = employeeJpaRepository
                    .save(new Employee(6, "Diana", "Black", Role.FLIGHT_ATTENDANT));

            Instant tomorrow = Instant.now().truncatedTo(ChronoUnit.DAYS).plus(1, ChronoUnit.DAYS);

            flightJpaRepository.save(new Flight(
                    prg,
                    lhr,
                    "A12",
                    tomorrow.plus(10, ChronoUnit.HOURS),
                    tomorrow.plus(12, ChronoUnit.HOURS),
                    a320,
                    captain1,
                    coPilot1,
                    List.of(crew1)));

            flightJpaRepository.save(new Flight(
                    lhr,
                    prg,
                    "B23",
                    tomorrow.plus(14, ChronoUnit.HOURS),
                    tomorrow.plus(16, ChronoUnit.HOURS),
                    b737,
                    captain2,
                    coPilot2,
                    List.of(crew2)));
        };
    }
}
