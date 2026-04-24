package cz.muni.fi.pa165.airportservice.application.mapper;

import cz.muni.fi.pa165.airportservice.domain.model.Airport;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportUpdatedEvent;

public final class AirportEventMapper {
    private AirportEventMapper() {
    }

    public static AirportCreatedEvent toCreatedEvent(Airport airport) {
        if (airport == null) {
            return null;
        }

        return new AirportCreatedEvent(
                airport.getId(),
                airport.getAirportCode(),
                airport.getCity(),
                airport.getCountry(),
                airport.getTimeZone(),
                airport.getXCoordinate(),
                airport.getYCoordinate()
        );
    }

    public static AirportUpdatedEvent toUpdatedEvent(Airport airport) {
        if (airport == null) {
            return null;
        }

        return new AirportUpdatedEvent(
                airport.getId(),
                airport.getAirportCode(),
                airport.getCity(),
                airport.getCountry(),
                airport.getTimeZone(),
                airport.getXCoordinate(),
                airport.getYCoordinate()
        );
    }
}
