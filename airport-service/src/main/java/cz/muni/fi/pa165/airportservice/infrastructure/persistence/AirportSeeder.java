package cz.muni.fi.pa165.airportservice.infrastructure.persistence;

import cz.muni.fi.pa165.airportservice.domain.model.Airport;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class AirportSeeder {
    private final Map<Integer, Airport> airports = new HashMap<>();
    private final AtomicInteger nextId = new AtomicInteger();

    public AirportSeeder() {
        seed();
    }

    public List<Airport> getAll() {
        return airports.values().stream()
                .sorted(Comparator.comparing(Airport::getId))
                .toList();
    }

    public Optional<Airport> getById(int id) {
        return Optional.ofNullable(airports.get(id));
    }

    public Airport create(Airport airport) {
        validateUniqueAirportCode(airport, null);
        Airport airportToStore = airport.getId() == null ? withId(airport, nextId.incrementAndGet()) : airport;
        Airport previous = airports.putIfAbsent(airportToStore.getId(), airportToStore);

        if (previous != null) {
            throw new IllegalArgumentException("Airport with id " + airportToStore.getId() + " already exists");
        }

        nextId.updateAndGet(current -> Math.max(current, airportToStore.getId()));
        return airportToStore;
    }

    public Airport update(int id, Airport airport) {
        if (!airports.containsKey(id)) {
            throw new IllegalArgumentException("Airport with id " + id + " does not exist");
        }

        if (airport.getId() == null) {
            throw new IllegalArgumentException("Airport id in payload must not be null");
        }

        if (id != airport.getId()) {
            throw new IllegalArgumentException("Airport id in path and payload must match");
        }

        validateUniqueAirportCode(airport, id);
        airports.put(id, airport);
        return airport;
    }

    public void delete(int id) {
        airports.remove(id);
    }

    public void reset() {
        airports.clear();
        nextId.set(0);
        seed();
    }

    private void seed() {
        List<Airport> seedAirports = new ArrayList<>();
        seedAirports.add(new Airport(1, "Czech Republic", "Brno", "BRQ", ZoneId.of("Europe/Prague"), 120, 340));
        seedAirports.add(new Airport(2, "Austria", "Vienna", "VIE", ZoneId.of("Europe/Vienna"), 180, 310));
        seedAirports.add(new Airport(3, "United Kingdom", "London", "LHR", ZoneId.of("Europe/London"), 40, 280));

        for (Airport airport : seedAirports) {
            airports.put(airport.getId(), airport);
        }

        nextId.set(seedAirports.stream()
                .map(Airport::getId)
                .max(Integer::compareTo)
                .orElse(0));
    }

    private void validateUniqueAirportCode(Airport airport, Integer currentAirportId) {
        boolean codeInUse = airports.values().stream()
                .anyMatch(existingAirport ->
                        existingAirport.getAirportCode().equals(airport.getAirportCode())
                                && !existingAirport.getId().equals(currentAirportId));

        if (codeInUse) {
            throw new IllegalArgumentException("Airport with code " + airport.getAirportCode() + " already exists");
        }
    }

    private Airport withId(Airport airport, int id) {
        return new Airport(
                id,
                airport.getCountry(),
                airport.getCity(),
                airport.getAirportCode(),
                airport.getTimeZone(),
                airport.getXCoordinate(),
                airport.getYCoordinate()
        );
    }
}
