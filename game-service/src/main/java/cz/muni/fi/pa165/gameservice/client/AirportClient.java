package cz.muni.fi.pa165.gameservice.client;

import cz.muni.fi.pa165.gameservice.config.GameProperties;
import cz.muni.fi.pa165.gameservice.config.TokenHolder;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class AirportClient {

    private final RestClient restClient;

    public AirportClient(GameProperties props, TokenHolder tokenHolder) {
        this.restClient = RestClient.builder()
                .baseUrl(props.airportServiceUrl())
                .requestInterceptor((req, body, exec) -> {
                    String t = tokenHolder.getToken();
                    if (t != null) req.getHeaders().setBearerAuth(t);
                    return exec.execute(req, body);
                })
                .build();
    }

    public List<AirportDto> getAll() {
        return restClient.get()
                .uri("/api/airports")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }
}
