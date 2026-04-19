package cz.muni.fi.pa165.flightservice.application.mapper;

import cz.muni.fi.pa165.flightservice.application.dto.FlightCreateDTO;
import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;

import java.time.ZoneId;

public class FlightMapper {

    public static FlightDTO toDto(Flight flight) {
        if (flight == null) {
            return null;
        }

        return new FlightDTO(
                flight.getId(),
                flight.getCaptainId(),
                flight.getFirstOfficerId(),
                flight.getOrigin().getId(),
                flight.getOrigin().getCode(),
                flight.getDestination().getId(),
                flight.getDestination().getCode(),
                flight.getGateCode(),
                flight.getScheduledDeparture(),
                flight.getScheduledArrival(),
                flight.getActualDeparture(),
                flight.getActualArrival(),
                flight.getActualDeparture() != null
                        ? flight.getActualDeparture().atZone(flight.getOrigin().getTimeZoneId()) : null,
                flight.getActualArrival() != null
                        ? flight.getActualArrival().atZone(flight.getDestination().getTimeZoneId()) : null,
                flight.getCabinCrewIds(),
                flight.getStatus(),
                flight.getAircraftId()
        );
    }

    public static Flight fromCreateDto(FlightCreateDTO createDto) {
        if (createDto == null) {
            return null;
        }

//		TODO create Flight->Airport relation in ORM
        var origin = new Airport(
                createDto.getOriginId(),
                "PRG",
                "Václav Havel Airport Prague",
                "Prague",
                "Czech Republic",
                ZoneId.of("Europe/Prague")
        );
        var destination = new Airport(
                createDto.getDestinationId(),
                "JFK",
                "John F. Kennedy International Airport",
                "New York",
                "United States",
                ZoneId.of("America/New_York")
        );

        return new Flight(
                origin,
                destination,
                createDto.getGateCode(),
                createDto.getScheduledDeparture(),
                createDto.getScheduledArrival(),
                createDto.getAircraftId(),
                createDto.getCaptainId(),
                createDto.getFirstOfficerId(),
                createDto.getCabinCrewIds()
        );
    }
}