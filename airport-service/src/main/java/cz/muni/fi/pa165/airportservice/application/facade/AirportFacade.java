package cz.muni.fi.pa165.airportservice.application.facade;

import cz.muni.fi.pa165.airportservice.application.dto.AirportDistanceDto;
import cz.muni.fi.pa165.airportservice.application.dto.AirportDto;
import cz.muni.fi.pa165.airportservice.application.dto.AirportLocalTimeDto;
import cz.muni.fi.pa165.airportservice.application.service.AirportService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AirportFacade {
    private final AirportService airportService;

    public AirportFacade(AirportService airportService) {
        this.airportService = airportService;
    }

    public AirportDto create(AirportDto airportDto) {
        return airportService.create(airportDto);
    }

    public AirportDto update(int id, AirportDto airportDto) {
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
}
