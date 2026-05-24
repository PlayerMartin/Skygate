package cz.muni.fi.pa165.flightservice.presentation.rest;

import cz.muni.fi.pa165.flightservice.infrastructure.clock.SimulatedClock;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/clock")
public class ClockController {

    private final SimulatedClock simulatedClock;

    public ClockController(SimulatedClock simulatedClock) {
        this.simulatedClock = simulatedClock;
    }

    @PostMapping
    public Map<String, String> syncClock(@RequestBody Map<String, String> body) {
        Instant time = Instant.parse(body.get("time"));
        simulatedClock.set(time);
        return Map.of("status", "ok", "time", time.toString());
    }
}
