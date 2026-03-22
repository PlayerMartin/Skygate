package cz.muni.fi.pa165.airportservice.domain.repository;

import cz.muni.fi.pa165.airportservice.domain.model.Airport;

import java.util.List;
import java.util.Optional;

public interface AirportRepository {
    Airport create(Airport airport);

    Airport update(int id, Airport airport);

    void delete(int id);

    List<Airport> getAll();

    Optional<Airport> getById(int id);
}
