package cz.muni.fi.pa165.flightservice.application.messaging.listeners;

import cz.muni.fi.pa165.flightservice.application.mapper.FlightEventMapper;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.repository.AirportRepository;
import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportUpdatedEvent;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class AirportListener {
    private final AirportRepository airportRepository;

    public AirportListener(AirportRepository airportRepository) {
        this.airportRepository = airportRepository;
    }

    @JmsListener(destination = MessagingQueues.AIRPORT_EVENTS_QUEUE)
    public void onAirportCreated(AirportCreatedEvent event) {
        Airport airport = FlightEventMapper.toAirport(event);
        airportRepository.create(airport);
    }

    @JmsListener(destination = MessagingQueues.AIRPORT_EVENTS_QUEUE)
    public void onAirportUpdated(AirportUpdatedEvent event) {
        airportRepository.get(event.airportId()).ifPresent(airport -> {
            airport.setCode(event.airportCode());
            airport.setCity(event.city());
            airport.setCountry(event.country());
            airportRepository.update(airport);
        });
    }
}
