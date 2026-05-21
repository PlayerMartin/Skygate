package cz.muni.fi.pa165.flightservice.application.messaging.listeners;

import cz.muni.fi.pa165.flightservice.application.mapper.FlightEventMapper;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.model.Gate;
import cz.muni.fi.pa165.flightservice.domain.repository.AirportRepository;
import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportGateEvent;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportUpdatedEvent;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class AirportListener {
    private final AirportRepository airportRepository;

    public AirportListener(AirportRepository airportRepository) {
        this.airportRepository = airportRepository;
    }

    @JmsListener(
            destination = MessagingQueues.AIRPORT_EVENTS_QUEUE,
            selector = "_type = 'cz.muni.fi.pa165.shared.messaging.events.airport.AirportCreatedEvent'")
    @Transactional
    public void onAirportCreated(AirportCreatedEvent event) {
        Airport airport = FlightEventMapper.toAirport(event);
        airportRepository.create(airport);
    }

    @JmsListener(
            destination = MessagingQueues.AIRPORT_EVENTS_QUEUE,
            selector = "_type = 'cz.muni.fi.pa165.shared.messaging.events.airport.AirportUpdatedEvent'")
    @Transactional
    public void onAirportUpdated(AirportUpdatedEvent event) {
        Optional<Airport> airportOptional = airportRepository.getByForeignId(event.id());
        if (airportOptional.isEmpty()) {
            return;
        }

        Airport airport = airportOptional.get();
        airport.setXCoord(event.xCoord());
        airport.setYCoord(event.yCoord());

        Map<String, AirportGateEvent> incomingGatesByCode = event.gates().stream()
                .collect(Collectors.toMap(
                        AirportGateEvent::gateCode,
                        Function.identity(),
                        (existing, duplicate) -> existing));
        Set<String> incomingCodes = incomingGatesByCode.keySet();

        List<Gate> toRemove = airport.getGates().stream()
                .filter(g -> !incomingCodes.contains(g.getCode()))
                .toList();
        toRemove.forEach(airport::removeGate);

        incomingGatesByCode.forEach((code, gateEvent) -> {
            boolean exists = airport.getGates().stream()
                    .anyMatch(g -> g.getCode().equals(code));
            if (!exists) {
                airport.addGate(FlightEventMapper.toGate(gateEvent, airport));
            }
        });

        airportRepository.update(airport);
    }
}
