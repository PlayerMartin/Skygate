package cz.muni.fi.pa165.airportservice.application.service;

import cz.muni.fi.pa165.airportservice.application.dto.*;
import cz.muni.fi.pa165.airportservice.application.exception.AirportNotFoundException;
import cz.muni.fi.pa165.airportservice.application.mapper.AirportEventMapper;
import cz.muni.fi.pa165.airportservice.application.mapper.AirportMapper;
import cz.muni.fi.pa165.airportservice.application.messaging.AirportEventPublisher;
import cz.muni.fi.pa165.airportservice.domain.model.Airport;
import cz.muni.fi.pa165.airportservice.domain.repository.AirportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.List;

@Service
@Transactional
public class AirportService {
    private final AirportRepository airportRepository;
    private final AirportEventPublisher publisher;

    public AirportService(AirportRepository airportRepository, AirportEventPublisher publisher) {
        this.airportRepository = airportRepository;
        this.publisher = publisher;
    }

    public AirportDto create(CreateAirportDto airportDto) {
        var airport = airportRepository.create(AirportMapper.toDomain(airportDto));
        publisher.publishAirportCreatedEvent(AirportEventMapper.toCreatedEvent(airport));
        return AirportMapper.toDto(airport);
    }

    public AirportDto update(int id, UpdateAirportDto airportDto) {
        Airport existingAirport = getAirportByIdOrThrow(id);
        Airport airportToUpdate = AirportMapper.toDomain(airportDto);
        airportToUpdate.setWaitingPassengerCount(existingAirport.getWaitingPassengerCount());
        Airport updatedAirport = airportRepository.update(id, airportToUpdate);
        publisher.publishAirportUpdatedEvent(AirportEventMapper.toUpdatedEvent(updatedAirport));
        return AirportMapper.toDto(updatedAirport);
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
        if (n < 0) {
            throw new IllegalArgumentException("Number of waiting passengers to add must not be negative");
        }

        Airport airport = getAirportByIdOrThrow(id);
        airport.setWaitingPassengerCount(airport.getWaitingPassengerCount() + n);

        return AirportMapper.toDto(airportRepository.update(id, airport));
    }

    public AirportDto removeWaitingPassengers(int id, int n) {
        Airport airport = getAirportByIdOrThrow(id);
        airport.setWaitingPassengerCount(Math.max(0, airport.getWaitingPassengerCount() - n));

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
