package cz.muni.fi.pa165.flightservice.application.messaging.listeners;

import cz.muni.fi.pa165.flightservice.application.mapper.FlightEventMapper;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.model.Gate;
import cz.muni.fi.pa165.flightservice.domain.repository.AirportRepository;
import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportUpdatedEvent;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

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
        airportRepository.getByForeignId(event.id()).ifPresent(airport -> {
            airport.setXCoord(event.xCoord());
            airport.setYCoord(event.yCoord());

            Set<String> incomingCodes = event.gates().stream()
                    .map(g -> g.gateCode())
                    .collect(Collectors.toSet());

            List<Gate> toRemove = airport.getGates().stream()
                    .filter(g -> !incomingCodes.contains(g.getCode()))
                    .toList();
            toRemove.forEach(airport::removeGate);

            incomingCodes.forEach(code -> {
                boolean exists = airport.getGates().stream()
                        .anyMatch(g -> g.getCode().equals(code));
                if (!exists) {
                    Gate gate = new Gate(Objects.hash(event.id(), code), code, airport);
                    airport.addGate(gate);
                }
            });

            airportRepository.update(airport);
        });
    }
}
