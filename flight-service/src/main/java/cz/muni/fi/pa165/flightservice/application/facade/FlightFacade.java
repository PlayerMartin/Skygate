package cz.muni.fi.pa165.flightservice.application.facade;

import cz.muni.fi.pa165.flightservice.application.dto.FlightCreateDTO;
import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.application.service.FlightService;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FlightFacade {
    private final FlightService flightService;

    public FlightFacade(FlightService flightService) {
        this.flightService = flightService;
    }

    public List<FlightDTO> get(SearchFilter filter) {
        return flightService.get(filter);
    }

    public Optional<FlightDTO> get(int id) {
        return flightService.get(id);
    }

    public FlightDTO create(FlightCreateDTO createDto) {
        return flightService.create(createDto);
    }

    public Optional<FlightDTO> depart(int id, int passangerCount) {
        return flightService.depart(id, passangerCount);
    }

    public Optional<FlightDTO> delay(int id) {
        return flightService.delay(id);
    }

    public Optional<FlightDTO> complete(int id) {
        return flightService.complete(id);
    }

    public Optional<FlightDTO> cancel(int id) {
        return flightService.cancel(id);
    }

    public Optional<FlightDTO> setCaptain(int id, int captainId) {
        return flightService.setCaptain(id, captainId);
    }

    public Optional<FlightDTO> setCoPilot(int id, int firstOfficerId) {
        return flightService.setCoPilot(id, firstOfficerId);
    }

    public Optional<FlightDTO> addCabinCrew(int id, List<Integer> cabinCrewIds) {
        return flightService.addCabinCrew(id, cabinCrewIds);
    }

    public Optional<FlightDTO> removeCabinCrew(int id, List<Integer> cabinCrewIds) {
        return flightService.removeCabinCrew(id, cabinCrewIds);
    }

    public Optional<FlightDTO> reassignAircraft(int id, int aircraftId) {
        return flightService.reassignAircraft(id, aircraftId);
    }

    public Optional<FlightDTO> setOrigin(int id, int airportId) {
        return flightService.setOrigin(id, airportId);
    }

    public Optional<FlightDTO> setDestination(int id, int airportId) {
        return flightService.setDestination(id, airportId);
    }

    public Optional<FlightDTO> setGateCode(int id, String gateCode) {
        return flightService.setGateCode(id, gateCode);
    }

    public boolean delete(int id) {
        return flightService.delete(id);
    }
}