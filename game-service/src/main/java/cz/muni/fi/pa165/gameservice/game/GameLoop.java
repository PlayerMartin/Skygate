package cz.muni.fi.pa165.gameservice.game;

import cz.muni.fi.pa165.gameservice.client.AirportClient;
import cz.muni.fi.pa165.gameservice.client.AirportDto;
import cz.muni.fi.pa165.gameservice.client.FlightClient;
import cz.muni.fi.pa165.gameservice.client.FlightDto;
import cz.muni.fi.pa165.gameservice.client.PlaneClient;
import cz.muni.fi.pa165.gameservice.client.PlaneDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

@Component
public class GameLoop {
    private static final double DELAY_CHANCE = 0.5;
    private static final double CANCEL_CHANCE = 0.1;
    private static final int DEFAULT_TIME_SCALE = 60;

    private static final Logger log = LoggerFactory.getLogger(GameLoop.class);
    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("MM-dd HH:mm").withZone(ZoneOffset.UTC);

    private final FlightClient flightClient;
    private final AirportClient airportClient;
    private final PlaneClient planeClient;
    private final Random random = new Random();

    private volatile boolean running = false;
    private volatile int timeScale = DEFAULT_TIME_SCALE;
    private volatile Instant realStartTime;
    private volatile Instant simulatedStartTime;
    private volatile Instant simulatedNow;

    private final CopyOnWriteArrayList<String> eventLog = new CopyOnWriteArrayList<>();
    private volatile List<FlightDto> flights = List.of();
    private volatile List<PlaneDto> planes = List.of();
    private volatile List<AirportDto> airports = List.of();
    private volatile Map<Integer, PlaneDto> planeMap = Map.of();
    private final Map<Integer, Instant> delayUntil = new ConcurrentHashMap<>();

    public GameLoop(FlightClient flightClient, AirportClient airportClient, PlaneClient planeClient) {
        this.flightClient = flightClient;
        this.airportClient = airportClient;
        this.planeClient = planeClient;
    }

    public void start(int scale) {
        if (running) return;
        this.timeScale = scale;
        this.eventLog.clear();
        this.delayUntil.clear();

        List<FlightDto> flights = flightClient.getAll();
        this.flights = flights;

        Instant earliest = flights.stream()
                .map(FlightDto::scheduledDeparture)
                .filter(d -> d != null)
                .min(Instant::compareTo)
                .orElse(Instant.now());

        this.simulatedStartTime = earliest.minus(Duration.ofMinutes(5));
        this.realStartTime = Instant.now();
        this.simulatedNow = simulatedStartTime;
        this.running = true;

        addEvent("Simulation started. Time scale: " + timeScale + "x");
        log.info("Simulation started. simulatedStartTime={}, timeScale={}", simulatedStartTime, timeScale);
    }

    public void stop() {
        this.running = false;
        addEvent("Simulation stopped by user");
    }

    public GameState getState() {
        if (!running && flights.isEmpty()) {
            loadInitialData();
        }
        return new GameState(
                running,
                simulatedNow,
                timeScale,
                flights,
                planes,
                airports,
                new ArrayList<>(eventLog)
        );
    }

    @Scheduled(fixedDelay = 2000)
    public void tick() {
        if (!running) return;

        updateSimulatedTime();
        syncClocks();

        try {
            flights = flightClient.getAll();
            planes = planeClient.getAll();
            airports = airportClient.getAll();
            planeMap = planes.stream().collect(Collectors.toMap(PlaneDto::id, p -> p));

            processFlights(flights);
            checkStopCondition(flights);
        } catch (Exception e) {
            log.error("Error in game loop tick", e);
            addEvent("ERROR: " + e.getMessage());
        }
    }

    private void loadInitialData() {
        try {
            flights = flightClient.getAll();
            planes = planeClient.getAll();
            airports = airportClient.getAll();
            planeMap = planes.stream().collect(Collectors.toMap(PlaneDto::id, p -> p));
        } catch (Exception e) {
            log.warn("Failed to load initial data: {}", e.getMessage());
        }
    }

    private void updateSimulatedTime() {
        Duration realElapsed = Duration.between(realStartTime, Instant.now());
        simulatedNow = simulatedStartTime.plusMillis(realElapsed.toMillis() * timeScale);
    }

    private void syncClocks() {
        try {
            flightClient.syncClock(simulatedNow);
        } catch (Exception e) {
            log.warn("Clock sync failed (flight): {}", e.getMessage());
        }
        try {
            planeClient.syncClock(simulatedNow);
        } catch (Exception e) {
            log.warn("Clock sync failed (plane): {}", e.getMessage());
        }
    }

    private void processFlights(List<FlightDto> flights) {
        for (FlightDto flight : flights) {
            switch (flight.status()) {
                case "SCHEDULED" -> handleScheduled(flight);
                case "DELAYED" -> handleDelayed(flight);
                case "IN_PROGRESS" -> handleInProgress(flight);
                default -> { }
            }
        }
    }

    private void handleScheduled(FlightDto flight) {
        if (simulatedNow.isBefore(flight.scheduledDeparture())) return;

        if (isPlaneUnavailable(flight)) {
            try {
                flightClient.delay(flight.id());
                delayUntil.put(flight.id(), simulatedNow.plus(Duration.ofMinutes(15)));
                addEvent("Flight " + flight.id() + " delayed — plane " + planeUnavailableReason(flight));
            } catch (Exception e) {
                log.warn("Failed to delay flight {}: {}", flight.id(), e.getMessage());
            }
            return;
        }

        if (random.nextDouble() < DELAY_CHANCE) {
            int minutes = (1 + random.nextInt(4)) * 15;
            try {
                flightClient.delay(flight.id());
                delayUntil.put(flight.id(), simulatedNow.plus(Duration.ofMinutes(minutes)));
                addEvent("Flight " + flight.id() + " delayed by " + minutes + " min");
            } catch (Exception e) {
                log.warn("Failed to delay flight {}: {}", flight.id(), e.getMessage());
            }
            return;
        }

        departFlight(flight);
    }

    private void handleDelayed(FlightDto flight) {
        if (isPlaneUnavailable(flight)) return;

        Instant until = delayUntil.get(flight.id());
        if (until != null && simulatedNow.isBefore(until)) return;

        if (random.nextDouble() < CANCEL_CHANCE) {
            try {
                flightClient.cancel(flight.id());
                delayUntil.remove(flight.id());
                addEvent("Flight " + flight.id() + " cancelled");
            } catch (Exception e) {
                log.warn("Failed to cancel flight {}: {}", flight.id(), e.getMessage());
            }
            return;
        }

        delayUntil.remove(flight.id());
        departFlight(flight);
    }

    private void handleInProgress(FlightDto flight) {
        if (flight.actualDeparture() == null || flight.scheduledDeparture() == null || flight.scheduledArrival() == null) {
            return;
        }
        Duration flightDuration = Duration.between(flight.scheduledDeparture(), flight.scheduledArrival());
        Instant expectedArrival = flight.actualDeparture().plus(flightDuration);
        if (!simulatedNow.isBefore(expectedArrival)) {
            try {
                flightClient.complete(flight.id());
                addEvent("Flight " + flight.id() + " completed");
            } catch (Exception e) {
                log.warn("Failed to complete flight {}: {}", flight.id(), e.getMessage());
            }
        }
    }

    private void departFlight(FlightDto flight) {
        PlaneDto plane = planeMap.get(flight.aircraftId());
        int capacity = (plane != null && plane.model() != null) ? plane.model().capacity() : 100;
        int passengers = capacity - random.nextInt(Math.max(1, capacity / 2));

        try {
            flightClient.depart(flight.id(), passengers);
            addEvent("Flight " + flight.id() + " departed with " + passengers + " passengers");
        } catch (Exception e) {
            log.warn("Failed to depart flight {}: {}", flight.id(), e.getMessage());
        }
    }

    private boolean isPlaneUnavailable(FlightDto flight) {
        PlaneDto plane = planeMap.get(flight.aircraftId());
        if (plane == null) return false;
        return !"AVAILABLE".equals(plane.status());
    }

    private String planeUnavailableReason(FlightDto flight) {
        PlaneDto plane = planeMap.get(flight.aircraftId());
        if (plane == null) return "unknown";
        if ("IN_MAINTENANCE".equals(plane.status())) {
            String until = plane.maintenanceUntil() != null ? TIME_FMT.format(plane.maintenanceUntil()) : "-";
            return "in maintenance until " + until;
        }
        if ("IN_USE".equals(plane.status())) return "currently in use";
        return "unavailable";
    }

    private void checkStopCondition(List<FlightDto> flights) {
        boolean allDone = flights.stream()
                .allMatch(f -> "COMPLETED".equals(f.status()) || "CANCELLED".equals(f.status()));
        if (allDone && !flights.isEmpty()) {
            this.running = false;
            addEvent("All flights finished. Simulation complete!");
        }
    }

    private void addEvent(String message) {
        String time = simulatedNow != null ? TIME_FMT.format(simulatedNow) : "??:??";
        eventLog.add(time + " — " + message);
        if (eventLog.size() > 100) eventLog.remove(0);
    }

}
