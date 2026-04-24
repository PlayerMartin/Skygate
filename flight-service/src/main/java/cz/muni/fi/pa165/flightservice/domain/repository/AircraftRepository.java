package cz.muni.fi.pa165.flightservice.domain.repository;

import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;

import java.util.List;
import java.util.Optional;

public interface AircraftRepository {
    List<Aircraft> get();

    Optional<Aircraft> getByForeignId(int id);

    Optional<Aircraft> create(Aircraft aircraft);

    Optional<Aircraft> update(Aircraft aircraft);

    boolean delete(int id);
}
