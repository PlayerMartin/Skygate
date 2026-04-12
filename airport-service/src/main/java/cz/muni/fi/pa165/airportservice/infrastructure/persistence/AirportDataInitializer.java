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
                    new Airport(null, "Czech Republic", "Brno", "BRQ", ZoneId.of("Europe/Prague"), 120, 340),
                    new Airport(null, "Austria", "Vienna", "VIE", ZoneId.of("Europe/Vienna"), 180, 310),
                    new Airport(null, "United Kingdom", "London", "LHR", ZoneId.of("Europe/London"), 40, 280)
            ));
        };
    }
}
