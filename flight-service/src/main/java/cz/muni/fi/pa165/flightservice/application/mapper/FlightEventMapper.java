package cz.muni.fi.pa165.flightservice.application.mapper;

import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.employee.EmployeeCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.flight.FlightCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.flight.FlightUpdatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.plane.PlaneCreatedEvent;

import java.time.ZoneId;

public class FlightEventMapper {

    public static Airport toAirport(AirportCreatedEvent event) {
        if (event == null) {
            return null;
        }
        return new Airport(
                event.id(),
                event.airportCode(),
                event.airportCode(),
                event.city(),
                event.country(),
                ZoneId.of("UTC"));
    }

    public static Employee toEmployee(EmployeeCreatedEvent event) {
        if (event == null) {
            return null;
        }
        return new Employee(
                event.id(),
                event.firstName(),
                event.lastName(),
                event.role());
    }

    public static Aircraft toAircraft(PlaneCreatedEvent event) {
        if (event == null) {
            return null;
        }
        return new Aircraft(
                event.id(),
                event.registrationCode(),
                event.modelName(),
                event.capacity(),
                0,
                0 // TODO
        );
    }

    public static FlightCreatedEvent toCreatedEvent(Flight flight) {
        if (flight == null) {
            return null;
        }

        return new FlightCreatedEvent(
                flight.getId(),
                flight.getOrigin().getId(),
                flight.getDestination().getId(),
                flight.getGateCode(),
                flight.getScheduledDeparture(),
                flight.getScheduledArrival(),
                flight.getAircraft().getId(),
                flight.getCaptain().getId(),
                flight.getCoPilot().getId(),
                flight.getCabinCrew().stream().map(Employee::getId).toList());
    }

    public static FlightUpdatedEvent toUpdatedEvent(Flight flight) {
        if (flight == null) {
            return null;
        }

        return new FlightUpdatedEvent(
                flight.getId(),
                flight.getOrigin().getId(),
                flight.getDestination().getId(),
                flight.getGateCode(),
                flight.getScheduledDeparture(),
                flight.getScheduledArrival(),
                flight.getAircraft().getId(),
                flight.getCaptain().getId(),
                flight.getCoPilot().getId(),
                flight.getCabinCrew().stream().map(Employee::getId).toList(),
                0, // TODO
                flight.getStatus()
        );
    }
}
