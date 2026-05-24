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

            Flight firstFlight = flightJpaRepository.save(new Flight(
                    prg.get(), lhr.get(),
                    "A", "B",
                    tomorrow.plus(10, ChronoUnit.HOURS),
                    b738.get(),
                    captain.get(), coPilot.get(),
                    List.of(crew1.get())));

            Flight secondFlight = flightJpaRepository.save(new Flight(
                    lhr.get(), prg.get(),
                    "B", "A",
                    tomorrow.plus(14, ChronoUnit.HOURS),
                    a320.get(),
                    coPilot.get(), captain.get(),
                    crew2.map(List::of).orElseGet(List::of)));

            resourceUnavailabilityJpaRepository.saveAll(resourceUnavailabilityFor(firstFlight));
            resourceUnavailabilityJpaRepository.saveAll(resourceUnavailabilityFor(secondFlight));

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