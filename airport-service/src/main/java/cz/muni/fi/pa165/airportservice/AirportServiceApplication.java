package cz.muni.fi.pa165.airportservice;

import cz.muni.fi.pa165.shared.messaging.config.SharedMessagingConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@Import(SharedMessagingConfiguration.class)
@EnableScheduling
public class AirportServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AirportServiceApplication.class, args);
    }
}
