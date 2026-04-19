package cz.muni.fi.pa165.flightservice.domain.repository;

import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;

import java.util.List;
import java.util.Optional;

public interface FlightRepository {
    List<Flight> get(SearchFilter filter);

    Optional<Flight> get(int id);

    Optional<Flight> create(Flight flight);

    Optional<Flight> update(Flight flight);

    boolean delete(int id);
}
