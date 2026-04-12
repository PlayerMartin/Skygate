package cz.muni.fi.pa165.airportservice.application.mapper;

import cz.muni.fi.pa165.airportservice.application.dto.AirportDto;
import cz.muni.fi.pa165.airportservice.application.dto.CreateAirportDto;
import cz.muni.fi.pa165.airportservice.application.dto.UpdateAirportDto;
import cz.muni.fi.pa165.airportservice.domain.model.Airport;

import java.time.ZoneId;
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
                airport.getWaitingPassengerCount()
        );
    }

    public static Airport toDomain(UpdateAirportDto airportDto) {
        return new Airport(
                airportDto.id(),
                airportDto.country(),
                airportDto.city(),
                airportDto.airportCode(),
                ZoneId.of(airportDto.timeZone()),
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
                ZoneId.of(airportDto.timeZone()),
                airportDto.xCoordinate(),
                airportDto.yCoordinate()
        );
    }

    public static List<AirportDto> toDtoList(List<Airport> airports) {
        return airports.stream()
                .map(AirportMapper::toDto)
                .toList();
    }
}
