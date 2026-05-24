package cz.muni.fi.pa165.flightservice.infrastructure.clock;

import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class SimulatedClock {

    private volatile Instant simulatedTime;

    public Instant now() {
        Instant t = simulatedTime;
        return t != null ? t : Instant.now();
    }

    public void set(Instant time) {
        this.simulatedTime = time;
    }

    public void reset() {
        this.simulatedTime = null;
    }
}
