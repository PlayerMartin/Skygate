package cz.muni.fi.pa165.flightservice.infrastructure;

import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.infrastructure.aircraft.AircraftJpaRepository;
import cz.muni.fi.pa165.flightservice.infrastructure.airport.AirportJpaRepository;
import cz.muni.fi.pa165.flightservice.infrastructure.employee.EmployeeJpaRepository;
import cz.muni.fi.pa165.flightservice.infrastructure.flight.FlightJpaRepository;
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

            Airport prg = airportJpaRepository.save(new Airport(0, "PRG", "Václav Havel Airport Prague", "Prague",
                    "Czech Republic", ZoneId.of("Europe/Prague")));
            Airport lhr = airportJpaRepository.save(new Airport(0, "LHR", "London Heathrow Airport", "London",
                    "United Kingdom", ZoneId.of("Europe/London")));

            Aircraft a320 = aircraftJpaRepository.save(new Aircraft(0, "OK-ABC", "Airbus A320", 180));
            Aircraft b737 = aircraftJpaRepository.save(new Aircraft(0, "OK-DEF", "Boeing 737", 160));

            Employee pilot1 = employeeJpaRepository.save(new Employee(0, "John", "Doe", Employee.Role.PILOT));
            Employee pilot2 = employeeJpaRepository.save(new Employee(0, "Jane", "Smith", Employee.Role.PILOT));
            Employee coPilot1 = employeeJpaRepository.save(new Employee(0, "Robert", "Brown", Employee.Role.CO_PILOT));
            Employee coPilot2 = employeeJpaRepository.save(new Employee(0, "Alice", "White", Employee.Role.CO_PILOT));
            Employee crew1 = employeeJpaRepository
                    .save(new Employee(0, "Charlie", "Green", Employee.Role.FLIGHT_ATTENDANT));
            Employee crew2 = employeeJpaRepository
                    .save(new Employee(0, "Diana", "Black", Employee.Role.FLIGHT_ATTENDANT));

            Instant tomorrow = Instant.now().truncatedTo(ChronoUnit.DAYS).plus(1, ChronoUnit.DAYS);

            flightJpaRepository.save(new Flight(
                    prg,
                    lhr,
                    "A12",
                    tomorrow.plus(10, ChronoUnit.HOURS),
                    tomorrow.plus(12, ChronoUnit.HOURS),
                    a320,
                    pilot1,
                    coPilot1,
                    List.of(crew1)));

            flightJpaRepository.save(new Flight(
                    lhr,
                    prg,
                    "B23",
                    tomorrow.plus(14, ChronoUnit.HOURS),
                    tomorrow.plus(16, ChronoUnit.HOURS),
                    b737,
                    pilot2,
                    coPilot2,
                    List.of(crew2)));
        };
    }
}
