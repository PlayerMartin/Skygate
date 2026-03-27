package cz.muni.fi.pa165.flightservice.infrastructure;

import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.repository.FlightRepository;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class InMemoryFlightRepository implements FlightRepository {
    private final Map<Integer, Flight> flights = new ConcurrentHashMap<>();
    private int IdGenerator = 0;

    @Override
    public List<Flight> get(SearchFilter filter) {
        return flights.values().stream()
                .filter(flight -> matchesFilter(flight, filter))
                .collect(Collectors.toList());
    }

    @Override
    public Flight get(int id) {
        return flights.get(id);
    }

    @Override
    public boolean add(Flight flight) {
        if (flight == null) {
            return false;
        }
        flight.setID(IdGenerator);
        flights.put(IdGenerator++, flight);
        return true;
    }

    @Override
    public boolean update(int id, Flight flight) {
        if (flight == null || !flights.containsKey(id)) {
            return false;
        }
        flights.put(id, flight);
        return true;
    }

    @Override
    public boolean delete(int id) {
        return flights.remove(id) != null;
    }

    private boolean matchesFilter(Flight flight, SearchFilter filter) {
        if (filter == null) {
            return true;
        }

        if (filter.getAircraftID() != null && flight.getAircraftId() != filter.getAircraftID()) {
            return false;
        }

        if (filter.getOriginAirportID() != null && flight.getOrigin().getId() != filter.getOriginAirportID()) {
            return false;
        }

        if (filter.getDestinationAirportID() != null && flight.getDestination().getId() != filter.getDestinationAirportID()) {
            return false;
        }

        if (filter.getDepartureTime() != null && !flight.getScheduledDeparture().isAfter(filter.getDepartureTime())) {
            return false;
        }

        if (filter.getArrivalTime() != null && !flight.getScheduledArrival().isBefore(filter.getArrivalTime())) {
            return false;
        }

        return true;
    }
}