package cz.muni.fi.pa165.flightservice.application.service;

import cz.muni.fi.pa165.flightservice.application.dto.FlightCreateDTO;
import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.application.exception.FlightReservationConflictException;
import cz.muni.fi.pa165.flightservice.application.mapper.FlightEventMapper;
import cz.muni.fi.pa165.flightservice.application.mapper.FlightMapper;
import cz.muni.fi.pa165.flightservice.application.messaging.FlightEventPublisher;
import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.repository.AircraftRepository;
import cz.muni.fi.pa165.flightservice.domain.repository.AirportRepository;
import cz.muni.fi.pa165.flightservice.domain.repository.EmployeeRepository;
import cz.muni.fi.pa165.flightservice.domain.repository.FlightRepository;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import cz.muni.fi.pa165.flightservice.infrastructure.clock.SimulatedClock;
import cz.muni.fi.pa165.shared.enums.flight.FlightStatus;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

@Service
@Transactional
public class FlightService {
    private static final Duration RESERVATION_BUFFER = Duration.ofMinutes(30);
    private static final List<FlightStatus> RESERVATION_BLOCKING_STATUSES = List.of(
            FlightStatus.SCHEDULED,
            FlightStatus.DELAYED,
            FlightStatus.IN_PROGRESS);

    private final FlightRepository flightRepository;
    private final AircraftRepository aircraftRepository;
    private final AirportRepository airportRepository;
    private final EmployeeRepository employeeRepository;
    private final FlightEventPublisher eventPublisher;
    private final SimulatedClock clock;

    public FlightService(
            FlightRepository flightRepository,
            AircraftRepository aircraftRepository,
            AirportRepository airportRepository,
            EmployeeRepository employeeRepository,
            FlightEventPublisher eventPublisher,
            SimulatedClock clock) {
        this.flightRepository = flightRepository;
        this.aircraftRepository = aircraftRepository;
        this.airportRepository = airportRepository;
        this.employeeRepository = employeeRepository;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<FlightDTO> get(SearchFilter filter) {
        return flightRepository.get(filter).stream()
                .map(FlightMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<FlightDTO> get(int id) {
        return flightRepository.get(id).map(FlightMapper::toDto);
    }

    @Transactional
    public FlightDTO create(FlightCreateDTO dto) {
        Airport origin = airportRepository.getByForeignId(dto.originId())
                .orElseThrow(() -> new EntityNotFoundException("Airport not found: " + dto.originId()));
        Airport destination = airportRepository.getByForeignId(dto.destinationId())
                .orElseThrow(() -> new EntityNotFoundException("Airport not found: " + dto.destinationId()));
        Aircraft aircraft = aircraftRepository.getByForeignId(dto.aircraftId())
                .orElseThrow(() -> new EntityNotFoundException("Aircraft not found: " + dto.aircraftId()));
        Employee captain = employeeRepository.getByForeignId(dto.captainId())
                .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + dto.captainId()));
        Employee coPilot = employeeRepository.getByForeignId(dto.coPilotId())
                .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + dto.coPilotId()));
        List<Employee> cabinCrew = dto.cabinCrewIds().stream()
                .map(crewId -> employeeRepository.getByForeignId(crewId)
                        .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + crewId)))
                .toList();

        Flight flight = Flight.builder()
                .origin(origin)
                .destination(destination)
                .departureGateCode(dto.departureGateCode())
                .arrivalGateCode(dto.arrivalGateCode())
                .scheduledDeparture(dto.scheduledDeparture())
                .aircraft(aircraft)
                .withCrew(captain, coPilot, cabinCrew)
                .build();

        validateReservationAvailability(flight);

        Flight created = flightRepository.create(flight)
                .orElseThrow(() -> new IllegalStateException("Failed to create flight"));

        eventPublisher.publishFlightCreated(FlightEventMapper.toCreatedEvent(created));
        return FlightMapper.toDto(created);
    }

    @Transactional
    public Optional<FlightDTO> depart(int id, int passengerCount) {
        return updateFlight(id, f -> f.depart(clock.now(), passengerCount));
    }

    @Transactional
    public Optional<FlightDTO> delay(int id) {
        return updateFlight(id, Flight::delay);
    }

    @Transactional
    public Optional<FlightDTO> complete(int id) {
        return updateFlight(id, f -> f.complete(clock.now()));
    }

    @Transactional
    public Optional<FlightDTO> cancel(int id) {
        return updateFlight(id, Flight::cancel);
    }

    @Transactional
    public Optional<FlightDTO> setPilot(int id, int pilotId) {
        Employee captain = employeeRepository.getByForeignId(pilotId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + pilotId));
        return updateFlight(id, f -> f.setPilot(captain));
    }

    @Transactional
    public Optional<FlightDTO> setCoPilot(int id, int coPilotId) {
        Employee coPilot = employeeRepository.getByForeignId(coPilotId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + coPilotId));
        return updateFlight(id, f -> f.setCoPilot(coPilot));
    }

    @Transactional
    public Optional<FlightDTO> addCabinCrew(int id, List<Integer> cabinCrewIds) {
        List<Employee> crew = resolveEmployees(cabinCrewIds);
        return updateFlight(id, f -> crew.forEach(f::addCabinCrew));
    }

    @Transactional
    public Optional<FlightDTO> removeCabinCrew(int id, List<Integer> cabinCrewIds) {
        List<Employee> crew = resolveEmployees(cabinCrewIds);
        return updateFlight(id, f -> crew.forEach(f::removeCabinCrew));
    }

    @Transactional
    public Optional<FlightDTO> reassignAircraft(int id, int aircraftId) {
        Aircraft aircraft = aircraftRepository.getByForeignId(aircraftId)
                .orElseThrow(() -> new EntityNotFoundException("Aircraft not found: " + aircraftId));
        return updateFlight(id, f -> f.reassignAircraft(aircraft));
    }

    @Transactional
    public Optional<FlightDTO> setOrigin(int id, int originId, String departureGateCode) {
        Airport origin = airportRepository.getByForeignId(originId)
                .orElseThrow(() -> new EntityNotFoundException("Airport not found: " + originId));
        return updateFlight(id, f -> f.setOrigin(origin, departureGateCode));
    }

    @Transactional
    public Optional<FlightDTO> setDestination(int id, int destinationId, String arrivalGateCode) {
        Airport destination = airportRepository.getByForeignId(destinationId)
                .orElseThrow(() -> new EntityNotFoundException("Airport not found: " + destinationId));
        return updateFlight(id, f -> f.setDestination(destination, arrivalGateCode));
    }

    public boolean delete(int id) {
        return flightRepository.delete(id);
    }

    private Optional<FlightDTO> updateFlight(int id, Consumer<Flight> action) {
        return flightRepository.get(id)
                .map(f -> {
                    action.accept(f);
                    return f;
                })
                .flatMap(flightRepository::update)
                .map(f -> {
                    eventPublisher.publishFlightUpdated(FlightEventMapper.toUpdatedEvent(f));
                    return FlightMapper.toDto(f);
                });
    }

    private List<Employee> resolveEmployees(List<Integer> ids) {
        return ids.stream()
                .map(empId -> employeeRepository.getByForeignId(empId)
                        .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + empId)))
                .toList();
    }

    private void validateReservationAvailability(Flight candidate) {
        List<Integer> employeeIds = allEmployeeIds(candidate);

        List<Flight> conflicts = flightRepository.getReservationConflicts(
                candidate.getAircraft().getForeignId(),
                candidate.getOrigin().getForeignId(),
                candidate.getDepartureGateCode(),
                candidate.getDestination().getForeignId(),
                candidate.getArrivalGateCode(),
                employeeIds,
                candidate.getScheduledDeparture().minus(RESERVATION_BUFFER),
                candidate.getScheduledArrival().plus(RESERVATION_BUFFER),
                RESERVATION_BLOCKING_STATUSES);

        if (!conflicts.isEmpty()) {
            throw new FlightReservationConflictException(buildReservationConflictMessage(candidate, conflicts));
        }
    }

    private List<Integer> allEmployeeIds(Flight flight) {
        List<Integer> employeeIds = new ArrayList<>();
        employeeIds.add(flight.getPilot().getForeignId());
        employeeIds.add(flight.getCoPilot().getForeignId());
        flight.getCabinCrew().stream()
                .map(Employee::getForeignId)
                .forEach(employeeIds::add);
        return employeeIds.stream().distinct().toList();
    }

    private String buildReservationConflictMessage(Flight candidate, List<Flight> conflicts) {
        Set<String> details = new LinkedHashSet<>();
        for (Flight conflict : conflicts) {
            collectAircraftConflict(candidate, conflict, details);
            collectGateConflicts(candidate, conflict, details);
            collectEmployeeConflicts(candidate, conflict, details);
        }

        if (details.isEmpty()) {
            return "Requested flight resources are already reserved by another active flight";
        }
        return "Requested flight resources are already reserved: " + String.join("; ", details);
    }

    private void collectAircraftConflict(Flight candidate, Flight conflict, Set<String> details) {
        int aircraftId = candidate.getAircraft().getForeignId();
        if (conflict.getAircraft().getForeignId() == aircraftId) {
            details.add("aircraft " + aircraftId + " by flight " + conflict.getId());
        }
    }

    private void collectGateConflicts(Flight candidate, Flight conflict, Set<String> details) {
        List<AirportGate> candidateAirportGates = List.of(
                new AirportGate(candidate.getOrigin().getForeignId(), candidate.getDepartureGateCode()),
                new AirportGate(candidate.getDestination().getForeignId(), candidate.getArrivalGateCode()));
        List<AirportGate> conflictAirportGates = List.of(
                new AirportGate(conflict.getOrigin().getForeignId(), conflict.getDepartureGateCode()),
                new AirportGate(conflict.getDestination().getForeignId(), conflict.getArrivalGateCode()));

        for (AirportGate candidateAirportGate : candidateAirportGates) {
            for (AirportGate conflictAirportGate : conflictAirportGates) {
                if (candidateAirportGate.airportId() == conflictAirportGate.airportId()
                        && Objects.equals(candidateAirportGate.gateCode(), conflictAirportGate.gateCode())) {
                    details.add("gate " + candidateAirportGate.gateCode()
                            + " at airport " + candidateAirportGate.airportId()
                            + " by flight " + conflict.getId());
                }
            }
        }
    }

    private void collectEmployeeConflict(Flight candidate, Flight conflict, Set<String> details) {
        Set<Integer> candidateEmployeeIds = new LinkedHashSet<>(allEmployeeIds(candidate));
        allEmployeeIds(conflict).stream()
                .filter(candidateEmployeeIds::contains)
                .forEach(employeeId -> details.add("employee " + employeeId + " by flight " + conflict.getId()));
    }

    private void collectEmployeeConflicts(Flight candidate, Flight conflict, Set<String> details) {
        collectEmployeeConflict(candidate, conflict, details);
    }

    private record AirportGate(int airportId, String gateCode) {
    }
}