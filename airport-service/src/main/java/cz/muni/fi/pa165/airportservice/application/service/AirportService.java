package cz.muni.fi.pa165.airportservice.application.service;

import cz.muni.fi.pa165.airportservice.application.dto.AirportDto;
import cz.muni.fi.pa165.airportservice.application.dto.AirportDistanceDto;
import cz.muni.fi.pa165.airportservice.application.dto.AirportLocalTimeDto;
import cz.muni.fi.pa165.airportservice.application.mapper.AirportMapper;
import cz.muni.fi.pa165.airportservice.domain.model.Airport;
import cz.muni.fi.pa165.airportservice.domain.repository.AirportRepository;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.util.List;

@Service
public class AirportService {
    private final AirportRepository airportRepository;

    public AirportService(AirportRepository airportRepository) {
        this.airportRepository = airportRepository;
    }

    public AirportDto create(AirportDto airportDto) {
        return AirportMapper.toDto(airportRepository.create(AirportMapper.toDomain(airportDto)));
    }

    public AirportDto update(int id, AirportDto airportDto) {
        return AirportMapper.toDto(airportRepository.update(id, AirportMapper.toDomain(airportDto)));
    }

    public void delete(int id) {
        airportRepository.delete(id);
    }

    public List<AirportDto> getAll() {
        return AirportMapper.toDtoList(airportRepository.getAll());
    }

    public AirportDto getById(int id) {
        return airportRepository.getById(id)
                .map(AirportMapper::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Airport with id " + id + " does not exist"));
    }

    public AirportDistanceDto getDistanceBetween(int fromAirportId, int toAirportId) {
        Airport fromAirport = airportRepository.getById(fromAirportId)
                .orElseThrow(() -> new IllegalArgumentException("Airport with id " + fromAirportId + " does not exist"));
        Airport toAirport = airportRepository.getById(toAirportId)
                .orElseThrow(() -> new IllegalArgumentException("Airport with id " + toAirportId + " does not exist"));

        double distance = Math.hypot(
                fromAirport.getXCoordinate() - toAirport.getXCoordinate(),
                fromAirport.getYCoordinate() - toAirport.getYCoordinate()
        );

        return new AirportDistanceDto(fromAirportId, toAirportId, distance);
    }

    public AirportLocalTimeDto getLocalTime(int id) {
        Airport airport = airportRepository.getById(id)
                .orElseThrow(() -> new IllegalArgumentException("Airport with id " + id + " does not exist"));

        ZonedDateTime localTime = ZonedDateTime.now(airport.getTimeZone());

        return new AirportLocalTimeDto(
                airport.getId(),
                airport.getAirportCode(),
                airport.getTimeZone().getId(),
                localTime.toString()
        );
    }
}
