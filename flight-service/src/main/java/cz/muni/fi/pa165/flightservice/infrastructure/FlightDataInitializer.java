package cz.muni.fi.pa165.flightservice.infrastructure;

import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.model.ResourceType;
import cz.muni.fi.pa165.flightservice.domain.model.ResourceUnavailability;
import cz.muni.fi.pa165.flightservice.domain.model.ResourceUnavailabilityReason;
import cz.muni.fi.pa165.flightservice.infrastructure.aircraft.AircraftJpaRepository;
import cz.muni.fi.pa165.flightservice.infrastructure.airport.AirportJpaRepository;
import cz.muni.fi.pa165.flightservice.infrastructure.employee.EmployeeJpaRepository;
import cz.muni.fi.pa165.flightservice.infrastructure.flight.FlightJpaRepository;
import cz.muni.fi.pa165.flightservice.infrastructure.resource.ResourceUnavailabilityJpaRepository;
import cz.muni.fi.pa165.shared.enums.flight.FlightStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Configuration
public class FlightDataInitializer {
    private static final Duration AIRCRAFT_PREPARATION_BUFFER = Duration.ofMinutes(30);
    private static final Duration AIRCRAFT_TURNAROUND_BUFFER = Duration.ofMinutes(45);
    private static final Duration GATE_RESERVATION_WINDOW = Duration.ofMinutes(30);
    private static final Duration MANDATORY_REST_DURATION = Duration.ofHours(12);
    private static final Duration MANDATORY_REST_MIN_FLIGHT_DURATION = Duration.ofHours(8);

    private static final List<FlightStatus> RESERVATION_BLOCKING_STATUSES = List.of(
            FlightStatus.SCHEDULED,
            FlightStatus.DELAYED,
            FlightStatus.IN_PROGRESS);

    private static final Logger log = LoggerFactory.getLogger(FlightDataInitializer.class);

    @Bean
    ApplicationRunner flightSeedDataLoader(
            FlightJpaRepository flightJpaRepository,
            AirportJpaRepository airportJpaRepository,
            AircraftJpaRepository aircraftJpaRepository,
            EmployeeJpaRepository employeeJpaRepository,
            ResourceUnavailabilityJpaRepository resourceUnavailabilityJpaRepository) {
        return args -> {
            if (flightJpaRepository.count() > 0) {
                rebuildResourceUnavailability(flightJpaRepository, resourceUnavailabilityJpaRepository);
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
            Optional<Employee> pilot3 = employeeJpaRepository.findByForeignId(5);
            Optional<Employee> pilot4 = employeeJpaRepository.findByForeignId(6);
            Optional<Employee> pilot5 = employeeJpaRepository.findByForeignId(7);
            Optional<Employee> pilot6 = employeeJpaRepository.findByForeignId(8);
            Optional<Employee> pilot7 = employeeJpaRepository.findByForeignId(9);
            Optional<Employee> pilot8 = employeeJpaRepository.findByForeignId(10);
            Optional<Employee> crew3 = employeeJpaRepository.findByForeignId(11);
            Optional<Employee> crew4 = employeeJpaRepository.findByForeignId(12);

            if (prg.isEmpty() || lhr.isEmpty() || vie.isEmpty() || muc.isEmpty()
                    || waw.isEmpty() || bud.isEmpty() || brq.isEmpty()
                    || b738.isEmpty() || a320.isEmpty() || a380.isEmpty() || e175.isEmpty()
                    || pilot1.isEmpty() || pilot2.isEmpty() || pilot3.isEmpty() || pilot4.isEmpty()
                    || pilot5.isEmpty() || pilot6.isEmpty() || pilot7.isEmpty() || pilot8.isEmpty()
                    || crew1.isEmpty() || crew3.isEmpty() || crew4.isEmpty()) {
                log.warn("Reference data not yet available via events. Skipping flight seed.");
                return;
            }

            Instant tomorrow = Instant.now().truncatedTo(ChronoUnit.DAYS).plus(1, ChronoUnit.DAYS);
            List<Employee> cabinCrew1 = List.of(crew1.get());
            List<Employee> cabinCrew2 = crew2.map(List::of).orElse(cabinCrew1);
            List<Employee> cabinCrew3 = List.of(crew3.get());
            List<Employee> cabinCrew4 = List.of(crew4.get());

            List<Flight> flights = new ArrayList<>();

            // Plane 1 (Boeing 737-800): PRG -> LHR -> MUC -> PRG — crew: pilot1 + pilot2
            flights.add(flightJpaRepository.save(new Flight(
                    prg.get(), lhr.get(), "A", "B",
                    tomorrow.plus(1, ChronoUnit.HOURS),
                    b738.get(), pilot1.get(), pilot2.get(), cabinCrew1)));

            flights.add(flightJpaRepository.save(new Flight(
                    lhr.get(), muc.get(), "B", "A",
                    tomorrow.plus(4, ChronoUnit.HOURS),
                    b738.get(), pilot1.get(), pilot2.get(), cabinCrew1)));

            flights.add(flightJpaRepository.save(new Flight(
                    muc.get(), prg.get(), "A", "C",
                    tomorrow.plus(7, ChronoUnit.HOURS),
                    b738.get(), pilot1.get(), pilot2.get(), cabinCrew1)));

            // Plane 2 (Airbus A320): VIE -> WAW -> BUD -> VIE — crew: pilot3 + pilot4
            flights.add(flightJpaRepository.save(new Flight(
                    vie.get(), waw.get(), "A", "B",
                    tomorrow.plus(90, ChronoUnit.MINUTES),
                    a320.get(), pilot3.get(), pilot4.get(), cabinCrew2)));

            flights.add(flightJpaRepository.save(new Flight(
                    waw.get(), bud.get(), "B", "A",
                    tomorrow.plus(4, ChronoUnit.HOURS),
                    a320.get(), pilot3.get(), pilot4.get(), cabinCrew2)));

            flights.add(flightJpaRepository.save(new Flight(
                    bud.get(), vie.get(), "A", "B",
                    tomorrow.plus(7, ChronoUnit.HOURS),
                    a320.get(), pilot3.get(), pilot4.get(), cabinCrew2)));

            // Plane 3 (Airbus A380): PRG -> LHR -> WAW — crew: pilot5 + pilot6
            flights.add(flightJpaRepository.save(new Flight(
                    prg.get(), lhr.get(), "B", "A",
                    tomorrow.plus(2, ChronoUnit.HOURS),
                    a380.get(), pilot5.get(), pilot6.get(), cabinCrew3)));

            flights.add(flightJpaRepository.save(new Flight(
                    lhr.get(), waw.get(), "A", "C",
                    tomorrow.plus(5, ChronoUnit.HOURS),
                    a380.get(), pilot5.get(), pilot6.get(), cabinCrew3)));

            // Plane 4 (Embraer E175): BRQ -> MUC -> BRQ — crew: pilot7 + pilot8
            flights.add(flightJpaRepository.save(new Flight(
                    brq.get(), muc.get(), "A", "B",
                    tomorrow.plus(1, ChronoUnit.HOURS),
                    e175.get(), pilot7.get(), pilot8.get(), cabinCrew4)));

            flights.add(flightJpaRepository.save(new Flight(
                    muc.get(), brq.get(), "B", "A",
                    tomorrow.plus(3, ChronoUnit.HOURS),
                    e175.get(), pilot7.get(), pilot8.get(), cabinCrew4)));

            for (Flight flight : flights) {
                resourceUnavailabilityJpaRepository.saveAll(resourceUnavailabilityFor(flight));
            }

            log.info("Flight seed data created successfully");
        };
    }

    private static void rebuildResourceUnavailability(
            FlightJpaRepository flightJpaRepository,
            ResourceUnavailabilityJpaRepository resourceUnavailabilityJpaRepository) {
        List<Flight> flights = flightJpaRepository.findAllWithAssociations();

        flights.forEach(flight ->
                resourceUnavailabilityJpaRepository.deleteBySourceFlightId(flight.getId()));

        flights.stream()
                .filter(FlightDataInitializer::isReservationBlocking)
                .map(FlightDataInitializer::resourceUnavailabilityFor)
                .forEach(resourceUnavailabilityJpaRepository::saveAll);
    }

    private static boolean isReservationBlocking(Flight flight) {
        return RESERVATION_BLOCKING_STATUSES.contains(flight.getStatus());
    }

    private static List<ResourceUnavailability> resourceUnavailabilityFor(Flight flight) {
        List<ResourceUnavailability> entries = new ArrayList<>();
        Instant departure = flight.getScheduledDeparture();
        Instant arrival = flight.getScheduledArrival();

        entries.add(new ResourceUnavailability(
                ResourceType.AIRCRAFT,
                String.valueOf(flight.getAircraft().getForeignId()),
                departure.minus(AIRCRAFT_PREPARATION_BUFFER),
                arrival.plus(AIRCRAFT_TURNAROUND_BUFFER),
                ResourceUnavailabilityReason.FLIGHT,
                flight.getId()));

        entries.add(new ResourceUnavailability(
                ResourceType.GATE,
                gateResourceId(flight.getOrigin().getForeignId(), flight.getDepartureGateCode()),
                departure.minus(GATE_RESERVATION_WINDOW),
                departure.plus(GATE_RESERVATION_WINDOW),
                ResourceUnavailabilityReason.FLIGHT,
                flight.getId()));

        entries.add(new ResourceUnavailability(
                ResourceType.GATE,
                gateResourceId(flight.getDestination().getForeignId(), flight.getArrivalGateCode()),
                arrival.minus(GATE_RESERVATION_WINDOW),
                arrival.plus(GATE_RESERVATION_WINDOW),
                ResourceUnavailabilityReason.FLIGHT,
                flight.getId()));

        allEmployeeIds(flight).forEach(employeeId -> entries.add(new ResourceUnavailability(
                ResourceType.EMPLOYEE,
                String.valueOf(employeeId),
                departure,
                arrival,
                ResourceUnavailabilityReason.FLIGHT,
                flight.getId())));

        if (requiresMandatoryRest(flight)) {
            allEmployeeIds(flight).forEach(employeeId -> entries.add(new ResourceUnavailability(
                    ResourceType.EMPLOYEE,
                    String.valueOf(employeeId),
                    arrival,
                    arrival.plus(MANDATORY_REST_DURATION),
                    ResourceUnavailabilityReason.MANDATORY_REST,
                    flight.getId())));
        }

        return entries;
    }

    private static boolean requiresMandatoryRest(Flight flight) {
        return Duration.between(flight.getScheduledDeparture(), flight.getScheduledArrival())
                .compareTo(MANDATORY_REST_MIN_FLIGHT_DURATION) > 0;
    }

    private static List<Integer> allEmployeeIds(Flight flight) {
        List<Integer> employeeIds = new ArrayList<>();
        employeeIds.add(flight.getPilot().getForeignId());
        employeeIds.add(flight.getCoPilot().getForeignId());
        flight.getCabinCrew().stream()
                .map(Employee::getForeignId)
                .forEach(employeeIds::add);
        return employeeIds.stream().distinct().toList();
    }

    private static String gateResourceId(int airportId, String gateCode) {
        return airportId + ":" + gateCode;
    }
}
