package cz.muni.fi.pa165.flightservice.application.messaging.listeners;

import cz.muni.fi.pa165.flightservice.application.mapper.FlightEventMapper;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.model.Gate;
import cz.muni.fi.pa165.flightservice.domain.repository.AirportRepository;
import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportGateEvent;
import cz.muni.fi.pa165.shared.messaging.events.airport.AirportUpdatedEvent;
import cz.muni.fi.pa165.flightservice.domain.model.messaging.ProcessedJmsEvent;
import cz.muni.fi.pa165.flightservice.infrastructure.messaging.ProcessedJmsEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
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
public class AirportEventListener {
    private static final Logger log = LoggerFactory.getLogger(AirportEventListener.class);
    private final AirportRepository airportRepository;
    private final ProcessedJmsEventRepository processedJmsEventRepository;

    public AirportEventListener(AirportRepository airportRepository,
            ProcessedJmsEventRepository processedJmsEventRepository) {
        this.airportRepository = airportRepository;
        this.processedJmsEventRepository = processedJmsEventRepository;
    }

    @JmsListener(destination = MessagingQueues.AIRPORT_CREATED_EVENT_QUEUE)
    @Transactional
    public void handleAirportCreated(AirportCreatedEvent event) {
        log.info("Received AirportCreatedEvent eventId={} airportId={}", event.eventId(), event.id());
        try {
            processedJmsEventRepository.save(new ProcessedJmsEvent(event.eventId().toString()));
        } catch (DataIntegrityViolationException e) {
            log.info("Duplicate AirportCreatedEvent eventId={} entityId={}, skipped", event.eventId(), event.id());
            return;
        }

        airportRepository.getByForeignId(event.id()).ifPresentOrElse(
                existing -> {
                    existing.setXCoord(event.xCoord());
                    existing.setYCoord(event.yCoord());
                    airportRepository.update(existing);
                },
                () -> {
                    Airport airport = FlightEventMapper.toAirport(event);
                    airportRepository.create(airport);
                });
        log.info("Processed AirportCreatedEvent eventId={} entityId={}", event.eventId(), event.id());
    }

    @JmsListener(destination = MessagingQueues.AIRPORT_UPDATED_EVENT_QUEUE)
    @Transactional
    public void handleAirportUpdated(AirportUpdatedEvent event) {
        log.info("Received AirportUpdatedEvent eventId={} airportId={}", event.eventId(), event.id());
        try {
            processedJmsEventRepository.save(new ProcessedJmsEvent(event.eventId().toString()));
        } catch (DataIntegrityViolationException e) {
            log.info("Duplicate AirportUpdatedEvent eventId={} entityId={}, skipped", event.eventId(), event.id());
            return;
        }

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
        log.info("Processed AirportUpdatedEvent eventId={} entityId={} gates={}", event.eventId(), event.id(),
                event.gates().size());
    }
}
