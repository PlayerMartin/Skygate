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
public class PlaneClient {

    private final RestClient restClient;

    public PlaneClient(GameProperties props, TokenHolder tokenHolder) {
        this.restClient = RestClient.builder()
                .baseUrl(props.planeServiceUrl())
                .requestInterceptor((req, body, exec) -> {
                    String t = tokenHolder.getToken();
                    if (t != null) req.getHeaders().setBearerAuth(t);
                    return exec.execute(req, body);
                })
                .build();
    }

    public List<PlaneDto> getAll() {
        return restClient.get()
                .uri("/api/planes")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public void syncClock(Instant time) {
        restClient.post()
                .uri("/api/clock")
                .body(Map.of("time", time.toString()))
                .retrieve()
                .toBodilessEntity();
    }
}
