package cz.muni.fi.pa165.airportservice.infrastructure.persistence;

import cz.muni.fi.pa165.airportservice.domain.model.Airport;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.ZoneId;
import java.util.List;

@Configuration
public class AirportDataInitializer {
    @Bean
    ApplicationRunner airportSeedDataLoader(AirportJpaRepository airportJpaRepository) {
        return args -> {
            if (airportJpaRepository.count() > 0) {
                return;
            }

            airportJpaRepository.saveAll(List.of(
                    new Airport(null, "Czech Republic", "Brno", "BRQ", ZoneId.of("Europe/Prague"), 1219, 239),
                    new Airport(null, "Austria", "Vienna", "VIE", ZoneId.of("Europe/Vienna"), 1210, 124),
                    new Airport(null, "Czech Republic", "Prague", "PRG", ZoneId.of("Europe/Prague"), 1041, 345),
                    new Airport(null, "Hungary", "Budapest", "BUD", ZoneId.of("Europe/Budapest"), 1407, 48),
                    new Airport(null, "Germany", "Munich", "MUC", ZoneId.of("Europe/Berlin"), 861, 151),
                    new Airport(null, "Poland", "Warsaw", "WAW", ZoneId.of("Europe/Warsaw"), 1531, 575),
                    new Airport(null, "United Kingdom", "London", "LHR", ZoneId.of("Europe/London"), -33, 498),
                    new Airport(null, "United States", "New York", "JFK", ZoneId.of("America/New_York"), -5388, -708),
                    new Airport(null, "Japan", "Tokyo", "HND", ZoneId.of("Asia/Tokyo"), 10209, -1275)
            ));
        };
    }
}
