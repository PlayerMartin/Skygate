package cz.muni.fi.pa165.flightservice.infrastructure;

import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.model.Gate;
import cz.muni.fi.pa165.shared.enums.employee.Role;
import cz.muni.fi.pa165.flightservice.infrastructure.aircraft.AircraftJpaRepository;
import cz.muni.fi.pa165.flightservice.infrastructure.airport.AirportJpaRepository;
import cz.muni.fi.pa165.flightservice.infrastructure.employee.EmployeeJpaRepository;
import cz.muni.fi.pa165.flightservice.infrastructure.flight.FlightJpaRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;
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

            Airport prg = new Airport(0, 1, 0, 0);
            prg.addGate(new Gate(java.util.Objects.hash(1, "A12"), "A12", prg));
            prg.addGate(new Gate(java.util.Objects.hash(1, "D78"), "D78", prg));
            prg = airportJpaRepository.save(prg);

            Airport lhr = new Airport(0, 2, 1000, 0);
            lhr.addGate(new Gate(java.util.Objects.hash(2, "B34"), "B34", lhr));
            lhr.addGate(new Gate(java.util.Objects.hash(2, "C56"), "C56", lhr));
            lhr = airportJpaRepository.save(lhr);

            Aircraft a320 = aircraftJpaRepository.save(new Aircraft(1, 180, 5000, 850));
            Aircraft b737 = aircraftJpaRepository.save(new Aircraft(2, 160, 4000, 800));

            Employee captain1 = employeeJpaRepository
                    .save(new Employee(1, Role.PILOT));
            Employee captain2 = employeeJpaRepository
                    .save(new Employee(2, Role.PILOT));
            Employee coPilot1 = employeeJpaRepository
                    .save(new Employee(3, Role.PILOT));
            Employee coPilot2 = employeeJpaRepository
                    .save(new Employee(4, Role.PILOT));
            Employee crew1 = employeeJpaRepository
                    .save(new Employee(5, Role.FLIGHT_ATTENDANT));
            Employee crew2 = employeeJpaRepository
                    .save(new Employee(6, Role.FLIGHT_ATTENDANT));

            Instant tomorrow = Instant.now().truncatedTo(ChronoUnit.DAYS).plus(1, ChronoUnit.DAYS);

            flightJpaRepository.save(new Flight(
                    prg,
                    lhr,
                    "A12",
                    "B34",
                    tomorrow.plus(10, ChronoUnit.HOURS),
                    a320,
                    captain1,
                    coPilot1,
                    List.of(crew1)));

            flightJpaRepository.save(new Flight(
                    lhr,
                    prg,
                    "C56",
                    "D78",
                    tomorrow.plus(14, ChronoUnit.HOURS),
                    b737,
                    captain2,
                    coPilot2,
                    List.of(crew2)));
        };
    }
}
