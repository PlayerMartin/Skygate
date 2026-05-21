package cz.muni.fi.pa165.airportservice.application.mapper;

import cz.muni.fi.pa165.airportservice.application.dto.AirportDto;
import cz.muni.fi.pa165.airportservice.application.dto.AirportGateDto;
import cz.muni.fi.pa165.airportservice.application.dto.CreateAirportDto;
import cz.muni.fi.pa165.airportservice.application.dto.UpdateAirportDto;
import cz.muni.fi.pa165.airportservice.application.exception.UnknownTimeZoneException;
import cz.muni.fi.pa165.airportservice.domain.model.Airport;
import cz.muni.fi.pa165.airportservice.domain.model.AirportGate;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;

public final class AirportMapper {
    private AirportMapper() {
    }

    public static AirportDto toDto(Airport airport) {
        return new AirportDto(
                airport.getId(),
                airport.getCountry(),
                airport.getCity(),
                airport.getAirportCode(),
                airport.getTimeZone().getId(),
                airport.getXCoordinate(),
                airport.getYCoordinate(),
                airport.getWaitingPassengerCount(),
                toGateDtoList(airport.getGates())
        );
    }

    public static AirportGateDto toGateDto(AirportGate gate) {
        return new AirportGateDto(
                gate.getId(),
                gate.getGateCode()
        );
    }

    public static Airport toDomain(UpdateAirportDto airportDto) {
        return new Airport(
                airportDto.id(),
                airportDto.country(),
                airportDto.city(),
                airportDto.airportCode(),
                toZoneId(airportDto.timeZone()),
                airportDto.xCoordinate(),
                airportDto.yCoordinate()
        );
    }

    public static Airport toDomain(CreateAirportDto airportDto) {
        return new Airport(
                null,
                airportDto.country(),
                airportDto.city(),
                airportDto.airportCode(),
                toZoneId(airportDto.timeZone()),
                airportDto.xCoordinate(),
                airportDto.yCoordinate()
        );
    }

    public static List<AirportDto> toDtoList(List<Airport> airports) {
        return airports.stream()
                .map(AirportMapper::toDto)
                .toList();
    }

    private static List<AirportGateDto> toGateDtoList(List<AirportGate> gates) {
        return gates.stream()
                .sorted(Comparator.comparing(AirportGate::getId, Comparator.nullsLast(Integer::compareTo)))
                .map(AirportMapper::toGateDto)
                .toList();
    }

    private static ZoneId toZoneId(String timeZoneId) {
        try {
            return ZoneId.of(timeZoneId);
        } catch (DateTimeException exception) {
            throw new UnknownTimeZoneException(timeZoneId);
        }
    }
}
