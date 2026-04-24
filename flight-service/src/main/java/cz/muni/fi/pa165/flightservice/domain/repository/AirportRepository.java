package cz.muni.fi.pa165.flightservice.domain.repository;

import cz.muni.fi.pa165.flightservice.domain.model.Airport;

import java.util.List;
import java.util.Optional;

public interface AirportRepository {
    List<Airport> get();

    Optional<Airport> getByForeignId(int id);

    Optional<Airport> create(Airport airport);

    Optional<Airport> update(Airport airport);

    boolean delete(int id);
}
