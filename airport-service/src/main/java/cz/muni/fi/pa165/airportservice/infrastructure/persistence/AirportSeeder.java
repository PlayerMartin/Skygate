package cz.muni.fi.pa165.airportservice.infrastructure.persistence;

import cz.muni.fi.pa165.airportservice.domain.model.Airport;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.util.*;

@Component
public class AirportSeeder {
    private final Map<Integer, Airport> airports = new HashMap<>();

    public AirportSeeder() {
        seed();
    }

    public List<Airport> getAll() {
        return airports.values().stream()
                .sorted(Comparator.comparingInt(Airport::getId))
                .toList();
    }

    public Optional<Airport> getById(int id) {
        return Optional.ofNullable(airports.get(id));
    }

    public Airport create(Airport airport) {
        validateUniqueAirportCode(airport, null);
        Airport previous = airports.putIfAbsent(airport.getId(), airport);

        if (previous != null) {
            throw new IllegalArgumentException("Airport with id " + airport.getId() + " already exists");
        }

        return airport;
    }

    public Airport update(int id, Airport airport) {
        if (!airports.containsKey(id)) {
            throw new IllegalArgumentException("Airport with id " + id + " does not exist");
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
}
