package cz.muni.fi.pa165.flightservice.application.service;

import cz.muni.fi.pa165.flightservice.application.dto.FlightCreateDTO;
import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.application.mapper.FlightMapper;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.repository.FlightRepository;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DefaultFlightService implements FlightService {
    private final FlightRepository flightRepository;

    public DefaultFlightService(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    @Override
    public List<FlightDTO> get(SearchFilter filter) {
        return flightRepository.get(filter).stream()
                .map(FlightMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public FlightDTO get(int id) {
        Flight flight = flightRepository.get(id);
        return FlightMapper.toDto(flight);
    }

    @Override
    public FlightDTO create(FlightCreateDTO createDto) {
        Flight flight = FlightMapper.fromCreateDto(createDto);
        var success = flightRepository.add(flight);
        if (!success) {
            throw new IllegalStateException("Failed to create flight");
        }
        return FlightMapper.toDto(flight);
    }

    @Override
    public FlightDTO depart(int id) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return null;
        flight.depart(ZonedDateTime.now().toInstant());
        save(id, flight);
        return FlightMapper.toDto(flight);
    }

    @Override
    public FlightDTO delay(int id) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return null;
        flight.delay();
        save(id, flight);
        return FlightMapper.toDto(flight);
    }

    @Override
    public FlightDTO complete(int id) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return null;
        flight.complete(ZonedDateTime.now().toInstant());
        save(id, flight);
        return FlightMapper.toDto(flight);
    }

    @Override
    public FlightDTO cancel(int id) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return null;
        flight.cancel();
        save(id, flight);
        return FlightMapper.toDto(flight);
    }

    @Override
    public FlightDTO addEmployees(int id, List<Integer> employeeIds) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return null;
        employeeIds.forEach(flight::addEmployee);
        save(id, flight);
        return FlightMapper.toDto(flight);
    }

    @Override
    public FlightDTO removeEmployees(int id, List<Integer> employeeIds) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return null;
        employeeIds.forEach(flight::removeEmployee);
        save(id, flight);
        return FlightMapper.toDto(flight);
    }

    @Override
    public FlightDTO reassignAircraft(int id, int aircraftId) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return null;
        flight.reassignAircraft(aircraftId);
        save(id, flight);
        return FlightMapper.toDto(flight);
    }

    @Override
    public FlightDTO setOrigin(int id, int airportId) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return null;
        flight.setOrigin(airportId);
        save(id, flight);
        return FlightMapper.toDto(flight);
    }

    @Override
    public FlightDTO setDestination(int id, int airportId) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return null;
        flight.setDestination(airportId);
        save(id, flight);
        return FlightMapper.toDto(flight);
    }

    @Override
    public FlightDTO setGateCode(int id, String gateCode) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return null;
        flight.setGateCode(gateCode);
        save(id, flight);
        return FlightMapper.toDto(flight);
    }

    @Override
    public boolean delete(int id) {
        return flightRepository.delete(id);
    }

    private void save(int id, Flight flight) {
        if (!flightRepository.update(id, flight)) {
            throw new IllegalStateException("Failed to update flight");
        }
    }
}