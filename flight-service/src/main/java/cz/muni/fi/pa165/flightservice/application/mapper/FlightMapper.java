package cz.muni.fi.pa165.flightservice.application.mapper;

import cz.muni.fi.pa165.flightservice.application.dto.FlightCreateDTO;
import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;

public class FlightMapper {

    public static FlightDTO toDto(Flight flight) {
        if (flight == null)
            return null;

        return new FlightDTO(
                flight.getId(),
                flight.getCaptain().getForeignId(),
                flight.getCoPilot().getForeignId(),
                flight.getOrigin().getForeignId(),
                flight.getDestination().getForeignId(),
                flight.getAircraft().getForeignId(),
                flight.getCabinCrew().stream().map(Employee::getForeignId).toList(),
                flight.getOrigin().getCode(),
                flight.getDestination().getCode(),
                flight.getGateCode(),
                flight.getScheduledDeparture(),
                flight.getScheduledArrival(),
                flight.getActualDeparture(),
                flight.getActualArrival(),
                flight.getActualDeparture() != null
                        ? flight.getActualDeparture().atZone(flight.getOrigin().getTimeZoneId())
                        : null,
                flight.getActualArrival() != null
                        ? flight.getActualArrival().atZone(flight.getDestination().getTimeZoneId())
                        : null,
                flight.getStatus()
        );
    }

    public static Flight fromCreateDto(FlightCreateDTO createDto) {
        if (createDto == null)
            return null;

        return new Flight(
                createDto.getOrigin(),
                createDto.getDestination(),
                createDto.getGateCode(),
                createDto.getScheduledDeparture(),
                createDto.getScheduledArrival(),
                createDto.getAircraft(),
                createDto.getCaptain(),
                createDto.getCoPilot(),
                createDto.getCabinCrew());
    }
}
