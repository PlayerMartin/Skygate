package cz.muni.fi.pa165.flightservice.application.mapper;

import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;

public class FlightMapper {

    public static FlightDTO toDto(Flight flight) {
        if (flight == null)
            return null;

        return new FlightDTO(
                flight.getId(),
                flight.getPilot().getForeignId(),
                flight.getCoPilot().getForeignId(),
                flight.getOrigin().getForeignId(),
                flight.getDestination().getForeignId(),
                flight.getAircraft().getForeignId(),
                flight.getPassengerCount(),
                flight.getCabinCrew().stream().map(Employee::getForeignId).toList(),
                flight.getDepartureGateCode(),
                flight.getArrivalGateCode(),
                flight.getScheduledDeparture(),
                flight.getScheduledArrival(),
                flight.getActualDeparture(),
                flight.getActualArrival(),
                flight.getStatus()
        );
    }
}
