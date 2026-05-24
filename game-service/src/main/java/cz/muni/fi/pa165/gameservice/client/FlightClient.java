package cz.muni.fi.pa165.gameservice.client;

import cz.muni.fi.pa165.gameservice.config.GameProperties;
import cz.muni.fi.pa165.gameservice.config.TokenHolder;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Component
public class FlightClient {

    private final RestClient restClient;

    public FlightClient(GameProperties props, TokenHolder tokenHolder) {
        this.restClient = RestClient.builder()
                .baseUrl(props.flightServiceUrl())
                .requestInterceptor((req, body, exec) -> {
                    String t = tokenHolder.getToken();
                    if (t != null) req.getHeaders().setBearerAuth(t);
                    return exec.execute(req, body);
                })
                .build();
    }

    public List<FlightDto> getAll() {
        return restClient.get()
                .uri("/api/flights")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public FlightDto depart(int flightId, int passengerCount) {
        return restClient.post()
                .uri("/api/flights/{id}/depart?passengerCount={n}", flightId, passengerCount)
                .retrieve()
                .body(FlightDto.class);
    }

    public FlightDto complete(int flightId) {
        return restClient.patch()
                .uri("/api/flights/{id}/complete", flightId)
                .retrieve()
                .body(FlightDto.class);
    }

    public FlightDto delay(int flightId) {
        return restClient.patch()
                .uri("/api/flights/{id}/delay", flightId)
                .retrieve()
                .body(FlightDto.class);
    }

    public FlightDto cancel(int flightId) {
        return restClient.patch()
                .uri("/api/flights/{id}/cancel", flightId)
                .retrieve()
                .body(FlightDto.class);
    }

    public void syncClock(Instant time) {
        restClient.post()
                .uri("/api/clock")
                .body(Map.of("time", time.toString()))
                .retrieve()
                .toBodilessEntity();
    }
}
