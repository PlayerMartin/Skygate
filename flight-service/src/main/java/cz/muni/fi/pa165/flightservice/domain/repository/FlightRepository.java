package cz.muni.fi.pa165.flightservice.domain.repository;

import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;

import java.util.List;

public interface FlightRepository {
    List<Flight> get(SearchFilter filter);

    Flight get(int id);

    boolean add(Flight flight);

    boolean update(int id, Flight flight);

    boolean delete(int id);
}
