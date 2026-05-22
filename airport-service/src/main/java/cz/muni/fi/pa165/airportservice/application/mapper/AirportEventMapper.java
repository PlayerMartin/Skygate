package cz.muni.fi.pa165.airportservice.application.mapper;

import cz.muni.fi.pa165.airportservice.domain.model.Airport;
import cz.muni.fi.pa165.airportservice.domain.model.AirportGate;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportGateEvent;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportUpdatedEvent;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public final class AirportEventMapper {
    private AirportEventMapper() {
    }

    public static AirportCreatedEvent toCreatedEvent(Airport airport) {
        if (airport == null) {
            return null;
        }

        return new AirportCreatedEvent(
                UUID.randomUUID(),
                airport.getId(),
                airport.getAirportCode(),
                airport.getCity(),
                airport.getCountry(),
                airport.getTimeZone(),
                airport.getXCoordinate(),
                airport.getYCoordinate(),
                toGateEvents(airport.getGates())
        );
    }

    public static AirportUpdatedEvent toUpdatedEvent(Airport airport) {
        if (airport == null) {
            return null;
        }

        return new AirportUpdatedEvent(
                UUID.randomUUID(),
                airport.getId(),
                airport.getAirportCode(),
                airport.getCity(),
                airport.getCountry(),
                airport.getTimeZone(),
                airport.getXCoordinate(),
                airport.getYCoordinate(),
                toGateEvents(airport.getGates())
        );
    }

    private static List<AirportGateEvent> toGateEvents(List<AirportGate> gates) {
        return gates.stream()
                .sorted(Comparator.comparing(AirportGate::getId, Comparator.nullsLast(Integer::compareTo)))
                .map(gate -> new AirportGateEvent(gate.getId(), gate.getGateCode()))
                .toList();
    }
}
