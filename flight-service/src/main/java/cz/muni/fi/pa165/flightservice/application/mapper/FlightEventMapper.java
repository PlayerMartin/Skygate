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

public class FlightEventMapper {

    public static Airport toAirport(AirportCreatedEvent event) {
        if (event == null) {
            return null;
        }
        return new Airport(
                0,
                event.id(),
                event.airportCode(),
                event.airportCode(),
                event.city(),
                event.country(),
                event.zoneId());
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
                event.speed(),
                event.rangeKm()
        );
    }

    public static FlightCreatedEvent toCreatedEvent(Flight flight) {
        if (flight == null) {
            return null;
        }

        return new FlightCreatedEvent(
                flight.getId(),
                flight.getOrigin().getForeignId(),
                flight.getDestination().getForeignId(),
                flight.getGateCode(),
                flight.getScheduledDeparture(),
                flight.getScheduledArrival(),
                flight.getAircraft().getForeignId(),
                flight.getCaptain().getForeignId(),
                flight.getCoPilot().getForeignId(),
                flight.getCabinCrew().stream().map(Employee::getForeignId).toList());
    }

    public static FlightUpdatedEvent toUpdatedEvent(Flight flight) {
        if (flight == null) {
            return null;
        }

        return new FlightUpdatedEvent(
                flight.getId(),
                flight.getOrigin().getForeignId(),
                flight.getDestination().getForeignId(),
                flight.getGateCode(),
                flight.getScheduledDeparture(),
                flight.getScheduledArrival(),
                flight.getAircraft().getForeignId(),
                flight.getCaptain().getForeignId(),
                flight.getCoPilot().getForeignId(),
                flight.getCabinCrew().stream().map(Employee::getForeignId).toList(),
                flight.getPassangerCount(),
                flight.getStatus()
        );
    }
}
