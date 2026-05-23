package cz.muni.fi.pa165.flightservice.infrastructure;

import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.infrastructure.aircraft.AircraftJpaRepository;
import cz.muni.fi.pa165.flightservice.infrastructure.airport.AirportJpaRepository;
import cz.muni.fi.pa165.flightservice.infrastructure.employee.EmployeeJpaRepository;
import cz.muni.fi.pa165.flightservice.infrastructure.flight.FlightJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Configuration
public class FlightDataInitializer {
    private static final Logger log = LoggerFactory.getLogger(FlightDataInitializer.class);

    @Bean
    ApplicationRunner flightSeedDataLoader(
            FlightJpaRepository flightJpaRepository,
            AirportJpaRepository airportJpaRepository,
            AircraftJpaRepository aircraftJpaRepository,
            EmployeeJpaRepository employeeJpaRepository) {
        return args -> {
            if (flightJpaRepository.count() > 0) {
                return;
            }

            log.info("Waiting for reference data to arrive via events...");
            Thread.sleep(Duration.ofSeconds(10).toMillis());

            Optional<Airport> prg = airportJpaRepository.findByForeignId(3);
            Optional<Airport> lhr = airportJpaRepository.findByForeignId(7);
            Optional<Aircraft> b738 = aircraftJpaRepository.findByForeignId(1);
            Optional<Aircraft> a320 = aircraftJpaRepository.findByForeignId(2);
            Optional<Employee> captain = employeeJpaRepository.findByForeignId(1);
            Optional<Employee> coPilot = employeeJpaRepository.findByForeignId(2);
            Optional<Employee> crew1 = employeeJpaRepository.findByForeignId(3);
            Optional<Employee> crew2 = employeeJpaRepository.findByForeignId(4);

            if (prg.isEmpty() || lhr.isEmpty() || b738.isEmpty() || a320.isEmpty()
                    || captain.isEmpty() || coPilot.isEmpty() || crew1.isEmpty()) {
                log.warn("Reference data not yet available via events. Skipping flight seed. " +
                        "Missing: prg={}, lhr={}, b738={}, a320={}, capt={}, co={}, crew1={}",
                        prg.isPresent(), lhr.isPresent(), b738.isPresent(), a320.isPresent(),
                        captain.isPresent(), coPilot.isPresent(), crew1.isPresent());
                return;
            }

            Instant tomorrow = Instant.now().truncatedTo(ChronoUnit.DAYS).plus(1, ChronoUnit.DAYS);

            flightJpaRepository.save(new Flight(
                    prg.get(), lhr.get(),
                    "A", "B",
                    tomorrow.plus(10, ChronoUnit.HOURS),
                    b738.get(),
                    captain.get(), coPilot.get(),
                    List.of(crew1.get())));

            flightJpaRepository.save(new Flight(
                    lhr.get(), prg.get(),
                    "B", "A",
                    tomorrow.plus(14, ChronoUnit.HOURS),
                    a320.get(),
                    coPilot.get(), captain.get(),
                    crew2.map(List::of).orElseGet(List::of)));

            log.info("Flight seed data created successfully");
        };
    }
}
