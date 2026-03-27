package cz.muni.fi.pa165.flightservice.application.service;

import cz.muni.fi.pa165.flightservice.application.dto.FlightCreateDTO;
import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;

import java.util.List;

public interface FlightService {
    List<FlightDTO> get(SearchFilter filter);

    FlightDTO get(int id);

    FlightDTO create(FlightCreateDTO createDto);

    FlightDTO depart(int id);

    FlightDTO delay(int id);

    FlightDTO complete(int id);

    FlightDTO cancel(int id);

    FlightDTO addEmployees(int id, List<Integer> employeeIds);

    FlightDTO removeEmployees(int id, List<Integer> employeeIds);

    FlightDTO reassignAircraft(int id, int aircraftId);

    FlightDTO setOrigin(int id, int airportId);

    FlightDTO setDestination(int id, int airportId);

    FlightDTO setGateCode(int id, String gateCode);

    boolean delete(int id);
}
