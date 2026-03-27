package cz.muni.fi.pa165.flightservice.application.mapper;

import cz.muni.fi.pa165.flightservice.application.dto.FlightCreateDTO;
import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;

import java.time.ZoneId;
import java.util.ArrayList;

public class FlightMapper {

    public static FlightDTO toDto(Flight flight) {
        if (flight == null) {
            return null;
        }

        return new FlightDTO(
                flight.getId(),
                flight.getOrigin().getId(),
                flight.getOrigin().getCode(),
                flight.getDestination().getId(),
                flight.getDestination().getCode(),
                flight.getGateCode(),
                flight.getScheduledDeparture(),
                flight.getScheduledArrival(),
                new ArrayList<>(flight.getEmployeeIds()),
                flight.getActualDeparture(),
                flight.getActualArrival(),
                flight.localActualArrival(),
                flight.getStatus(),
                flight.getAircraftId()
        );
    }

    public static Flight fromCreateDto(FlightCreateDTO createDto) {
        if (createDto == null) {
            return null;
        }

//		TODO create Flight->Airport relation in ORM
        return new Flight(
                new Airport(
                        createDto.getOriginId(),
                        "PRG",
                        "Václav Havel Airport Prague",
                        "Prague",
                        "Czech Republic",
                        ZoneId.of("Europe/Prague")
                ),
                new Airport(
                        createDto.getDestinationId(),
                        "JFK",
                        "John F. Kennedy International Airport",
                        "New York",
                        "United States",
                        ZoneId.of("America/New_York")
                ),
                createDto.getGateCode(),
                createDto.getScheduledDeparture(),
                createDto.getScheduledArrival(),
                createDto.getAircraftId()
        );
    }
}