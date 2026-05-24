package cz.muni.fi.pa165.airportservice.infrastructure.persistence;

import cz.muni.fi.pa165.airportservice.application.mapper.AirportEventMapper;
import cz.muni.fi.pa165.airportservice.application.messaging.AirportEventPublisher;
import cz.muni.fi.pa165.airportservice.domain.model.Airport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.ZoneId;
import java.util.List;

@Configuration
public class AirportDataInitializer {
    private static final Logger log = LoggerFactory.getLogger(AirportDataInitializer.class);

    @Bean
    ApplicationRunner airportSeedDataLoader(
            AirportJpaRepository airportJpaRepository,
            AirportEventPublisher eventPublisher) {
        return args -> {
            if (airportJpaRepository.count() > 0) {
                return;
            }

            List<Airport> saved = airportJpaRepository.saveAll(List.of(
                    withDefaultGates(
                            new Airport(null, "Czech Republic", "Brno", "BRQ", ZoneId.of("Europe/Prague"), 1219, 239)),
                    withDefaultGates(
                            new Airport(null, "Austria", "Vienna", "VIE", ZoneId.of("Europe/Vienna"), 1210, 124)),
                    withDefaultGates(new Airport(null, "Czech Republic", "Prague", "PRG", ZoneId.of("Europe/Prague"),
                            1041, 345)),
                    withDefaultGates(
                            new Airport(null, "Hungary", "Budapest", "BUD", ZoneId.of("Europe/Budapest"), 1407, 48)),
                    withDefaultGates(
                            new Airport(null, "Germany", "Munich", "MUC", ZoneId.of("Europe/Berlin"), 861, 151)),
                    withDefaultGates(
                            new Airport(null, "Poland", "Warsaw", "WAW", ZoneId.of("Europe/Warsaw"), 1531, 575)),
                    withDefaultGates(
                            new Airport(null, "United Kingdom", "London", "LHR", ZoneId.of("Europe/London"), -33, 498)),
                    withDefaultGates(new Airport(null, "United States", "New York", "JFK",
                            ZoneId.of("America/New_York"), -5388, -708)),
                    withDefaultGates(
                            new Airport(null, "Japan", "Tokyo", "HND", ZoneId.of("Asia/Tokyo"), 10209, -1275))));

            int[] passengerCounts = {350, 620, 800, 380, 450, 360, 1050, 400, 370};
            for (int i = 0; i < saved.size(); i++) {
                saved.get(i).setWaitingPassengerCount(passengerCounts[i]);
            }
            airportJpaRepository.saveAll(saved);

            saved.forEach(airport -> eventPublisher.publishAirportCreated(AirportEventMapper.toCreatedEvent(airport)));
            log.info("Published {} AirportCreated events for seed data", saved.size());
        };
    }

    private static Airport withDefaultGates(Airport airport) {
        airport.addGate("A");
        airport.addGate("B");
        airport.addGate("C");
        return airport;
    }
}
