package cz.muni.fi.pa165.airportservice.application.facade;

import cz.muni.fi.pa165.airportservice.application.dto.*;
import cz.muni.fi.pa165.airportservice.application.service.AirportService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AirportFacade {
    private final AirportService airportService;

    public AirportFacade(AirportService airportService) {
        this.airportService = airportService;
    }

    public AirportDto create(CreateAirportDto airportDto) {
        return airportService.create(airportDto);
    }

    public AirportDto update(int id, UpdateAirportDto airportDto) {
        return airportService.update(id, airportDto);
    }

    public void delete(int id) {
        airportService.delete(id);
    }

    public List<AirportDto> getAll() {
        return airportService.getAll();
    }

    public AirportDto getById(int id) {
        return airportService.getById(id);
    }

    public AirportDistanceDto getDistanceBetween(int fromAirportId, int toAirportId) {
        return airportService.getDistanceBetween(fromAirportId, toAirportId);
    }

    public AirportLocalTimeDto getLocalTime(int id) {
        return airportService.getLocalTime(id);
    }

    public AirportDto addRandomWaitingPassengers(int id) {
        return airportService.addRandomWaitingPassengers(id);
    }

    public AirportDto resetWaitingPassengers(int id) {
        return airportService.resetWaitingPassengers(id);
    }
}
