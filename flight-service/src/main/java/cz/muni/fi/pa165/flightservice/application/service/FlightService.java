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
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FlightService {
    private final FlightRepository flightRepository;

    public FlightService(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    public List<FlightDTO> get(SearchFilter filter) {
        return flightRepository.get(filter).stream()
                .map(FlightMapper::toDto)
                .collect(Collectors.toList());
    }

    public Optional<FlightDTO> get(int id) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return Optional.empty();
        return Optional.of(FlightMapper.toDto(flight));
    }

    public FlightDTO create(FlightCreateDTO createDto) {
        Flight flight = FlightMapper.fromCreateDto(createDto);
        var success = flightRepository.add(flight);
        if (!success) {
            throw new IllegalStateException("Failed to create flight");
        }
        return FlightMapper.toDto(flight);
    }

    public Optional<FlightDTO> depart(int id) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return Optional.empty();
        flight.depart(ZonedDateTime.now().toInstant());
        save(id, flight);
        return Optional.of(FlightMapper.toDto(flight));
    }

    public Optional<FlightDTO> delay(int id) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return Optional.empty();
        flight.delay();
        save(id, flight);
        return Optional.of(FlightMapper.toDto(flight));
    }

    public Optional<FlightDTO> complete(int id) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return Optional.empty();
        flight.complete(ZonedDateTime.now().toInstant());
        save(id, flight);
        return Optional.of(FlightMapper.toDto(flight));
    }

    public Optional<FlightDTO> cancel(int id) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return Optional.empty();
        flight.cancel();
        save(id, flight);
        return Optional.of(FlightMapper.toDto(flight));
    }

    public Optional<FlightDTO> setCaptain(int id, int captainId) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return Optional.empty();
        flight.setCaptainId(captainId);
        save(id, flight);
        return Optional.of(FlightMapper.toDto(flight));
    }

    public Optional<FlightDTO> setFirstOfficer(int id, int firstOfficerId) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return Optional.empty();
        flight.setFirstOfficerId(firstOfficerId);
        save(id, flight);
        return Optional.of(FlightMapper.toDto(flight));
    }

    public Optional<FlightDTO> addCabinCrew(int id, List<Integer> cabinCrewIds) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return Optional.empty();
        cabinCrewIds.forEach(flight::addCabinCrew);
        save(id, flight);
        return Optional.of(FlightMapper.toDto(flight));
    }

    public Optional<FlightDTO> removeCabinCrew(int id, List<Integer> cabinCrewIds) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return Optional.empty();
        cabinCrewIds.forEach(flight::removeCabinCrew);
        save(id, flight);
        return Optional.of(FlightMapper.toDto(flight));
    }

    public Optional<FlightDTO> reassignAircraft(int id, int aircraftId) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return Optional.empty();
        flight.reassignAircraft(aircraftId);
        save(id, flight);
        return Optional.of(FlightMapper.toDto(flight));
    }

    public Optional<FlightDTO> setOrigin(int id, int airportId) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return Optional.empty();
        flight.setOrigin(airportId);
        save(id, flight);
        return Optional.of(FlightMapper.toDto(flight));
    }

    public Optional<FlightDTO> setDestination(int id, int airportId) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return Optional.empty();
        flight.setDestination(airportId);
        save(id, flight);
        return Optional.of(FlightMapper.toDto(flight));
    }

    public Optional<FlightDTO> setGateCode(int id, String gateCode) {
        Flight flight = flightRepository.get(id);
        if (flight == null) return Optional.empty();
        flight.setGateCode(gateCode);
        save(id, flight);
        return Optional.of(FlightMapper.toDto(flight));
    }

    public boolean delete(int id) {
        return flightRepository.delete(id);
    }

    private void save(int id, Flight flight) {
        if (!flightRepository.update(id, flight)) {
            throw new IllegalStateException("Failed to update flight");
        }
    }
}