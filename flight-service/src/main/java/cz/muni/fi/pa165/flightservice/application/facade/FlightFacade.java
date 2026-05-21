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

    public Optional<FlightDTO> depart(int id, int passengerCount) {
        return flightService.depart(id, passengerCount);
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

    public Optional<FlightDTO> setPilot(int id, int pilotId) {
        return flightService.setPilot(id, pilotId);
    }

    public Optional<FlightDTO> setCoPilot(int id, int coPilotId) {
        return flightService.setCoPilot(id, coPilotId);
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

    public Optional<FlightDTO> setDepartureGateCode(int id, String departureGateCode) {
        return flightService.setDepartureGateCode(id, departureGateCode);
    }

    public Optional<FlightDTO> setArrivalGateCode(int id, String arrivalGateCode) {
        return flightService.setArrivalGateCode(id, arrivalGateCode);
    }

    public boolean delete(int id) {
        return flightService.delete(id);
    }
}