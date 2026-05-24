package cz.muni.fi.pa165.gameservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "game")
public record GameProperties(
        String flightServiceUrl,
        String airportServiceUrl,
        String planeServiceUrl
) {
}
