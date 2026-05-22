package cz.muni.fi.pa165.flightservice.infrastructure;

import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.model.Gate;
import cz.muni.fi.pa165.flightservice.domain.model.ResourceType;
import cz.muni.fi.pa165.flightservice.domain.model.ResourceUnavailability;
import cz.muni.fi.pa165.flightservice.domain.model.ResourceUnavailabilityReason;
import cz.muni.fi.pa165.flightservice.infrastructure.aircraft.AircraftJpaRepository;
import cz.muni.fi.pa165.flightservice.infrastructure.airport.AirportJpaRepository;
import cz.muni.fi.pa165.flightservice.infrastructure.employee.EmployeeJpaRepository;
import cz.muni.fi.pa165.flightservice.infrastructure.flight.FlightJpaRepository;
import cz.muni.fi.pa165.flightservice.infrastructure.resource.ResourceUnavailabilityJpaRepository;
import cz.muni.fi.pa165.shared.enums.employee.Role;
import cz.muni.fi.pa165.shared.enums.flight.FlightStatus;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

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

    @Bean
    ApplicationRunner flightSeedDataLoader(
            AircraftJpaRepository aircraftJpaRepository,
            AirportJpaRepository airportJpaRepository,
            EmployeeJpaRepository employeeJpaRepository,
            FlightJpaRepository flightJpaRepository,
            ResourceUnavailabilityJpaRepository resourceUnavailabilityJpaRepository) {
        return args -> {
            if (flightJpaRepository.count() > 0) {
                rebuildResourceUnavailability(flightJpaRepository, resourceUnavailabilityJpaRepository);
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

            Employee captain1 = employeeJpaRepository.save(new Employee(1, Role.PILOT));
            Employee captain2 = employeeJpaRepository.save(new Employee(2, Role.PILOT));
            Employee coPilot1 = employeeJpaRepository.save(new Employee(3, Role.PILOT));
            Employee coPilot2 = employeeJpaRepository.save(new Employee(4, Role.PILOT));
            Employee crew1 = employeeJpaRepository.save(new Employee(5, Role.FLIGHT_ATTENDANT));
            Employee crew2 = employeeJpaRepository.save(new Employee(6, Role.FLIGHT_ATTENDANT));

            Instant tomorrow = Instant.now().truncatedTo(ChronoUnit.DAYS).plus(1, ChronoUnit.DAYS);

            Flight firstFlight = flightJpaRepository.save(new Flight(
                    prg,
                    lhr,
                    "A12",
                    "B34",
                    tomorrow.plus(10, ChronoUnit.HOURS),
                    a320,
                    captain1,
                    coPilot1,
                    List.of(crew1)));

            Flight secondFlight = flightJpaRepository.save(new Flight(
                    lhr,
                    prg,
                    "C56",
                    "D78",
                    tomorrow.plus(14, ChronoUnit.HOURS),
                    b737,
                    captain2,
                    coPilot2,
                    List.of(crew2)));

            resourceUnavailabilityJpaRepository.saveAll(resourceUnavailabilityFor(firstFlight));
            resourceUnavailabilityJpaRepository.saveAll(resourceUnavailabilityFor(secondFlight));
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