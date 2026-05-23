package cz.muni.fi.pa165.flightservice.application.mapper;

import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.model.Gate;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportGateEvent;
import cz.muni.fi.pa165.shared.messaging.events.employee.EmployeeCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.employee.EmployeeUpdatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.flight.FlightCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.flight.FlightUpdatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.plane.PlaneCreatedEvent;

import java.util.UUID;

public class FlightEventMapper {

    public static Airport toAirport(AirportCreatedEvent event) {
        if (event == null) {
            return null;
        }
        Airport airport = new Airport(0, event.id(), event.xCoord(), event.yCoord());
        event.gates().stream()
                .map(gate -> toGate(gate, airport))
                .forEach(airport::addGate);
        return airport;
    }

    public static Gate toGate(AirportGateEvent event, Airport airport) {
        if (event == null) {
            return null;
        }
        return new Gate(event.id(), event.gateCode(), airport);
    }

    public static Employee toEmployee(EmployeeCreatedEvent event) {
        if (event == null) {
            return null;
        }
        return new Employee(event.id(), event.role());
    }

    public static Aircraft toAircraft(PlaneCreatedEvent event) {
        if (event == null) {
            return null;
        }
        return new Aircraft(event.id(), event.capacity(), event.rangeKm(), event.speed());
    }

    public static FlightCreatedEvent toCreatedEvent(Flight flight) {
        if (flight == null) {
            return null;
        }

        return new FlightCreatedEvent(
                UUID.randomUUID(),
                flight.getId(),
                flight.getOrigin().getForeignId(),
                flight.getDestination().getForeignId(),
                flight.getDepartureGateCode(),
                flight.getArrivalGateCode(),
                flight.getScheduledDeparture(),
                flight.getScheduledArrival(),
                flight.getAircraft().getForeignId(),
                flight.getPilot().getForeignId(),
                flight.getCoPilot().getForeignId(),
                flight.getCabinCrew().stream().map(Employee::getForeignId).toList());
    }

    public static FlightUpdatedEvent toUpdatedEvent(Flight flight) {
        if (flight == null) {
            return null;
        }

        return new FlightUpdatedEvent(
                UUID.randomUUID(),
                flight.getId(),
                flight.getOrigin().getForeignId(),
                flight.getDestination().getForeignId(),
                flight.getDepartureGateCode(),
                flight.getArrivalGateCode(),
                flight.getScheduledDeparture(),
                flight.getScheduledArrival(),
                flight.getAircraft().getForeignId(),
                flight.getPilot().getForeignId(),
                flight.getCoPilot().getForeignId(),
                flight.getCabinCrew().stream().map(Employee::getForeignId).toList(),
                flight.getPassengerCount(),
                flight.getStatus());
    }
}
