package cz.muni.fi.pa165.flightservice.application.service;

import cz.muni.fi.pa165.flightservice.application.dto.FlightCreateDTO;
import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.application.mapper.FlightMapper;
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
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

@Service
public class FlightService {
    private final FlightRepository flightRepository;
    private final AircraftRepository aircraftRepository;
    private final AirportRepository airportRepository;
    private final EmployeeRepository employeeRepository;
    private final SimulatedClock clock;

    public FlightService(
            FlightRepository flightRepository,
            AircraftRepository aircraftRepository,
            AirportRepository airportRepository,
            EmployeeRepository employeeRepository,
            SimulatedClock clock) {
        this.flightRepository = flightRepository;
        this.aircraftRepository = aircraftRepository;
        this.airportRepository = airportRepository;
        this.employeeRepository = employeeRepository;
        this.clock = clock;
    }

    public List<FlightDTO> get(SearchFilter filter) {
        return flightRepository.get(filter).stream()
                .map(FlightMapper::toDto)
                .toList();
    }

    public Optional<FlightDTO> get(int id) {
        return flightRepository.get(id).map(FlightMapper::toDto);
    }

    public Flight create(FlightCreateDTO dto) {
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

        return flightRepository.create(flight)
                .orElseThrow(() -> new IllegalStateException("Failed to create flight"));
    }

    public Optional<Flight> depart(int id, int passengerCount) {
        return updateFlight(id, f -> f.depart(clock.now(), passengerCount));
    }

    public Optional<Flight> delay(int id) {
        return updateFlight(id, Flight::delay);
    }

    public Optional<Flight> complete(int id) {
        return updateFlight(id, f -> f.complete(clock.now()));
    }

    public Optional<Flight> cancel(int id) {
        return updateFlight(id, Flight::cancel);
    }

    public Optional<Flight> setPilot(int id, int pilotId) {
        Employee captain = employeeRepository.getByForeignId(pilotId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + pilotId));
        return updateFlight(id, f -> f.setPilot(captain));
    }

    public Optional<Flight> setCoPilot(int id, int coPilotId) {
        Employee coPilot = employeeRepository.getByForeignId(coPilotId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + coPilotId));
        return updateFlight(id, f -> f.setCoPilot(coPilot));
    }

    public Optional<Flight> addCabinCrew(int id, List<Integer> cabinCrewIds) {
        List<Employee> crew = resolveEmployees(cabinCrewIds);
        return updateFlight(id, f -> crew.forEach(f::addCabinCrew));
    }

    public Optional<Flight> removeCabinCrew(int id, List<Integer> cabinCrewIds) {
        List<Employee> crew = resolveEmployees(cabinCrewIds);
        return updateFlight(id, f -> crew.forEach(f::removeCabinCrew));
    }

    public Optional<Flight> reassignAircraft(int id, int aircraftId) {
        Aircraft aircraft = aircraftRepository.getByForeignId(aircraftId)
                .orElseThrow(() -> new EntityNotFoundException("Aircraft not found: " + aircraftId));
        return updateFlight(id, f -> f.reassignAircraft(aircraft));
    }

    public Optional<Flight> setOrigin(int id, int originId, String departureGateCode) {
        Airport origin = airportRepository.getByForeignId(originId)
                .orElseThrow(() -> new EntityNotFoundException("Airport not found: " + originId));
        return updateFlight(id, f -> f.setOrigin(origin, departureGateCode));
    }

    public Optional<Flight> setDestination(int id, int destinationId, String arrivalGateCode) {
        Airport destination = airportRepository.getByForeignId(destinationId)
                .orElseThrow(() -> new EntityNotFoundException("Airport not found: " + destinationId));
        return updateFlight(id, f -> f.setDestination(destination, arrivalGateCode));
    }

    public boolean delete(int id) {
        return flightRepository.delete(id);
    }

    private Optional<Flight> updateFlight(int id, Consumer<Flight> action) {
        return flightRepository.get(id)
                .map(flight -> {
                    action.accept(flight);
                    return flight;
                })
                .flatMap(flightRepository::update);
    }

    private List<Employee> resolveEmployees(List<Integer> ids) {
        return ids.stream()
                .map(empId -> employeeRepository.getByForeignId(empId)
                        .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + empId)))
                .toList();
    }
}
