package cz.muni.fi.pa165.gameservice.game;

import cz.muni.fi.pa165.gameservice.client.AirportDto;
import cz.muni.fi.pa165.gameservice.client.FlightDto;
import cz.muni.fi.pa165.gameservice.client.PlaneDto;

import java.time.Instant;
import java.util.List;

public record GameState(
        boolean running,
        Instant simulatedNow,
        int timeScale,
        List<FlightDto> flights,
        List<PlaneDto> planes,
        List<AirportDto> airports,
        List<String> eventLog
) {
}
