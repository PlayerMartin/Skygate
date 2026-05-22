package cz.muni.fi.pa165.flightservice.application.service;

import cz.muni.fi.pa165.flightservice.application.dto.FlightCreateDTO;
import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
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
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

@Service
@Transactional
public class FlightService {
    private final FlightRepository flightRepository;
    private final AircraftRepository aircraftRepository;
    private final AirportRepository airportRepository;
    private final EmployeeRepository employeeRepository;
    private final ReservationService reservationService;
    private final FlightEventPublisher eventPublisher;

    public FlightService(
            FlightRepository flightRepository,
            AircraftRepository aircraftRepository,
            AirportRepository airportRepository,
            EmployeeRepository employeeRepository,
            ReservationService reservationService,
            FlightEventPublisher eventPublisher) {
        this.flightRepository = flightRepository;
        this.aircraftRepository = aircraftRepository;
        this.airportRepository = airportRepository;
        this.employeeRepository = employeeRepository;
        this.reservationService = reservationService;
        this.eventPublisher = eventPublisher;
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
        List<Employee> cabinCrew = resolveEmployees(dto.cabinCrewIds());

        Flight flight = Flight.builder()
                .origin(origin)
                .destination(destination)
                .departureGateCode(dto.departureGateCode())
                .arrivalGateCode(dto.arrivalGateCode())
                .scheduledDeparture(dto.scheduledDeparture())
                .aircraft(aircraft)
                .withCrew(captain, coPilot, cabinCrew)
                .build();

        reservationService.validateReservationAvailability(flight);

        Flight created = flightRepository.create(flight)
                .orElseThrow(() -> new IllegalStateException("Failed to create flight"));

        // populates resource Unavailability
        reservationService.syncReservationsForFlight(created);

        eventPublisher.publishFlightCreated(FlightEventMapper.toCreatedEvent(created));
        return FlightMapper.toDto(created);
    }

    @Transactional
    public Optional<FlightDTO> depart(int id, int passengerCount) {
        return updateFlight(id, f -> f.depart(ZonedDateTime.now().toInstant(), passengerCount));
    }

    @Transactional
    public Optional<FlightDTO> delay(int id) {
        return updateFlight(id, Flight::delay);
    }

    @Transactional
    public Optional<FlightDTO> complete(int id) {
        return updateFlight(id, f -> f.complete(ZonedDateTime.now().toInstant()));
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

    @Transactional
    public boolean delete(int id) {
        boolean deleted = flightRepository.delete(id);
        if (deleted) {
            reservationService.deleteResourceUnavailability(id);
        }
        return deleted;
    }

    private Optional<FlightDTO> updateFlight(int id, Consumer<Flight> action) {
        return flightRepository.get(id)
                .map(f -> {
                    action.accept(f);
                    reservationService.validateReservationAvailability(f);
                    return f;
                })
                .flatMap(flightRepository::update)
                .map(f -> {
                    reservationService.syncReservationsForFlight(f);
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
}