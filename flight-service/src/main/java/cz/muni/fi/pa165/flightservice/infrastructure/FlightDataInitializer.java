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

            Optional<Airport> brq = airportJpaRepository.findByForeignId(1);
            Optional<Airport> vie = airportJpaRepository.findByForeignId(2);
            Optional<Airport> prg = airportJpaRepository.findByForeignId(3);
            Optional<Airport> bud = airportJpaRepository.findByForeignId(4);
            Optional<Airport> muc = airportJpaRepository.findByForeignId(5);
            Optional<Airport> waw = airportJpaRepository.findByForeignId(6);
            Optional<Airport> lhr = airportJpaRepository.findByForeignId(7);

            Optional<Aircraft> b738 = aircraftJpaRepository.findByForeignId(1);
            Optional<Aircraft> a320 = aircraftJpaRepository.findByForeignId(2);
            Optional<Aircraft> a380 = aircraftJpaRepository.findByForeignId(3);
            Optional<Aircraft> e175 = aircraftJpaRepository.findByForeignId(4);

            Optional<Employee> pilot1 = employeeJpaRepository.findByForeignId(1);
            Optional<Employee> pilot2 = employeeJpaRepository.findByForeignId(2);
            Optional<Employee> crew1 = employeeJpaRepository.findByForeignId(3);
            Optional<Employee> crew2 = employeeJpaRepository.findByForeignId(4);

            if (prg.isEmpty() || lhr.isEmpty() || vie.isEmpty() || muc.isEmpty()
                    || waw.isEmpty() || bud.isEmpty() || brq.isEmpty()
                    || b738.isEmpty() || a320.isEmpty() || a380.isEmpty() || e175.isEmpty()
                    || pilot1.isEmpty() || pilot2.isEmpty() || crew1.isEmpty()) {
                log.warn("Reference data not yet available via events. Skipping flight seed.");
                return;
            }

            Instant tomorrow = Instant.now().truncatedTo(ChronoUnit.DAYS).plus(1, ChronoUnit.DAYS);
            List<Employee> cabinCrew1 = List.of(crew1.get());
            List<Employee> cabinCrew2 = crew2.map(List::of).orElse(cabinCrew1);

            // Plane 1 (Boeing 737-800): PRG -> LHR -> MUC -> PRG
            flightJpaRepository.save(new Flight(
                    prg.get(), lhr.get(), "A", "B",
                    tomorrow.plus(1, ChronoUnit.HOURS),
                    b738.get(), pilot1.get(), pilot2.get(), cabinCrew1));

            flightJpaRepository.save(new Flight(
                    lhr.get(), muc.get(), "B", "A",
                    tomorrow.plus(4, ChronoUnit.HOURS),
                    b738.get(), pilot2.get(), pilot1.get(), cabinCrew2));

            flightJpaRepository.save(new Flight(
                    muc.get(), prg.get(), "A", "C",
                    tomorrow.plus(7, ChronoUnit.HOURS),
                    b738.get(), pilot1.get(), pilot2.get(), cabinCrew1));

            // Plane 2 (Airbus A320): VIE -> WAW -> BUD -> VIE
            flightJpaRepository.save(new Flight(
                    vie.get(), waw.get(), "A", "B",
                    tomorrow.plus(90, ChronoUnit.MINUTES),
                    a320.get(), pilot2.get(), pilot1.get(), cabinCrew2));

            flightJpaRepository.save(new Flight(
                    waw.get(), bud.get(), "B", "A",
                    tomorrow.plus(4, ChronoUnit.HOURS),
                    a320.get(), pilot1.get(), pilot2.get(), cabinCrew1));

            flightJpaRepository.save(new Flight(
                    bud.get(), vie.get(), "A", "B",
                    tomorrow.plus(7, ChronoUnit.HOURS),
                    a320.get(), pilot2.get(), pilot1.get(), cabinCrew2));

            // Plane 3 (Airbus A380): PRG -> LHR -> WAW
            flightJpaRepository.save(new Flight(
                    prg.get(), lhr.get(), "B", "A",
                    tomorrow.plus(2, ChronoUnit.HOURS),
                    a380.get(), pilot1.get(), pilot2.get(), cabinCrew1));

            flightJpaRepository.save(new Flight(
                    lhr.get(), waw.get(), "A", "C",
                    tomorrow.plus(5, ChronoUnit.HOURS),
                    a380.get(), pilot2.get(), pilot1.get(), cabinCrew2));

            // Plane 4 (Embraer E175): BRQ -> MUC -> BRQ
            flightJpaRepository.save(new Flight(
                    brq.get(), muc.get(), "A", "B",
                    tomorrow.plus(1, ChronoUnit.HOURS),
                    e175.get(), pilot2.get(), pilot1.get(), cabinCrew2));

            flightJpaRepository.save(new Flight(
                    muc.get(), brq.get(), "B", "A",
                    tomorrow.plus(3, ChronoUnit.HOURS),
                    e175.get(), pilot1.get(), pilot2.get(), cabinCrew1));


            log.info("Flight seed data created successfully");
        };
    }
}
