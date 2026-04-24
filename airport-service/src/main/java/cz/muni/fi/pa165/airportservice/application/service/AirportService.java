package cz.muni.fi.pa165.airportservice.application.service;

import cz.muni.fi.pa165.airportservice.application.dto.*;
import cz.muni.fi.pa165.airportservice.application.exception.AirportNotFoundException;
import cz.muni.fi.pa165.airportservice.application.mapper.AirportMapper;
import cz.muni.fi.pa165.airportservice.application.messaging.AirportEventPublisher;
import cz.muni.fi.pa165.airportservice.domain.model.Airport;
import cz.muni.fi.pa165.airportservice.domain.repository.AirportRepository;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportCreatedEvent;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.util.List;

@Service
public class AirportService {
    private final AirportRepository airportRepository;
    private final AirportEventPublisher publisher;

    public AirportService(AirportRepository airportRepository, AirportEventPublisher publisher) {
        this.airportRepository = airportRepository;
        this.publisher = publisher;
    }

    public AirportDto create(CreateAirportDto airportDto) {
        var airport = airportRepository.create(AirportMapper.toDomain(airportDto));
        publisher.publishAirportCreatedEvent(
                new AirportCreatedEvent(
                        airport.getId(),
                        airport.getAirportCode(),
                        airport.getCity(),
                        airport.getCountry(),
                        airport.getTimeZone(),
                        airport.getXCoordinate(),
                        airport.getYCoordinate()
                )
        );
        return AirportMapper.toDto(airport);
    }

    public AirportDto update(int id, UpdateAirportDto airportDto) {
        Airport existingAirport = getAirportByIdOrThrow(id);
        Airport airportToUpdate = AirportMapper.toDomain(airportDto);
        airportToUpdate.setWaitingPassengerCount(existingAirport.getWaitingPassengerCount());
        return AirportMapper.toDto(airportRepository.update(id, airportToUpdate));
    }

    public void delete(int id) {
        airportRepository.delete(id);
    }

    public List<AirportDto> getAll() {
        return AirportMapper.toDtoList(airportRepository.getAll());
    }

    public AirportDto getById(int id) {
        return AirportMapper.toDto(getAirportByIdOrThrow(id));
    }

    public AirportDistanceDto getDistanceBetween(int fromAirportId, int toAirportId) {
        Airport fromAirport = airportRepository.getById(fromAirportId)
                .orElseThrow(() -> new AirportNotFoundException("Airport with id " + fromAirportId + " does not exist"));
        Airport toAirport = airportRepository.getById(toAirportId)
                .orElseThrow(() -> new AirportNotFoundException("Airport with id " + toAirportId + " does not exist"));

        double distance = Math.hypot(
                fromAirport.getXCoordinate() - toAirport.getXCoordinate(),
                fromAirport.getYCoordinate() - toAirport.getYCoordinate()
        );

        return new AirportDistanceDto(fromAirportId, toAirportId, distance);
    }

    public AirportLocalTimeDto getLocalTime(int id) {
        Airport airport = getAirportByIdOrThrow(id);

        ZonedDateTime localTime = ZonedDateTime.now(airport.getTimeZone());

        return new AirportLocalTimeDto(
                airport.getId(),
                airport.getAirportCode(),
                airport.getTimeZone().getId(),
                localTime.toString()
        );
    }

    public AirportDto addWaitingPassengers(int id, int n) {
        Airport airport = getAirportByIdOrThrow(id);
        airport.setWaitingPassengerCount(airport.getWaitingPassengerCount() + n);

        return AirportMapper.toDto(airportRepository.update(id, airport));
    }

    public AirportDto resetWaitingPassengers(int id) {
        Airport airport = getAirportByIdOrThrow(id);
        airport.setWaitingPassengerCount(0);

        return AirportMapper.toDto(airportRepository.update(id, airport));
    }

    private Airport getAirportByIdOrThrow(int id) {
        return airportRepository.getById(id)
                .orElseThrow(() -> new AirportNotFoundException("Airport with id " + id + " does not exist"));
    }
}
