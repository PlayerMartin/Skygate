package cz.muni.fi.pa165.flightservice.application.facade;

import cz.muni.fi.pa165.flightservice.application.dto.FlightCreateDTO;
import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.application.service.FlightService;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DefaultFlightFacade implements FlightFacade {
    private final FlightService flightService;

    public DefaultFlightFacade(FlightService flightService) {
        this.flightService = flightService;
    }

    @Override
    public List<FlightDTO> get(SearchFilter filter) {
        return flightService.get(filter);
    }

    @Override
    public FlightDTO get(int id) {
        return flightService.get(id);
    }

    @Override
    public FlightDTO create(FlightCreateDTO createDto) {
        return flightService.create(createDto);
    }

    @Override
    public FlightDTO depart(int id) {
        return flightService.depart(id);
    }

    @Override
    public FlightDTO delay(int id) {
        return flightService.delay(id);
    }

    @Override
    public FlightDTO complete(int id) {
        return flightService.complete(id);
    }

    @Override
    public FlightDTO cancel(int id) {
        return flightService.cancel(id);
    }

    @Override
    public FlightDTO addEmployees(int id, List<Integer> employeeIds) {
        return flightService.addEmployees(id, employeeIds);
    }

    @Override
    public FlightDTO removeEmployees(int id, List<Integer> employeeIds) {
        return flightService.removeEmployees(id, employeeIds);
    }

    @Override
    public FlightDTO reassignAircraft(int id, int aircraftId) {
        return flightService.reassignAircraft(id, aircraftId);
    }

    @Override
    public FlightDTO setOrigin(int id, int airportId) {
        return flightService.setOrigin(id, airportId);
    }

    @Override
    public FlightDTO setDestination(int id, int airportId) {
        return flightService.setDestination(id, airportId);
    }

    @Override
    public FlightDTO setGateCode(int id, String gateCode) {
        return flightService.setGateCode(id, gateCode);
    }

    @Override
    public boolean delete(int id) {
        return flightService.delete(id);
    }
}