package cz.muni.fi.pa165.planeservice.domain.repository;

import cz.muni.fi.pa165.planeservice.domain.model.Plane;

import java.util.List;
import java.util.Optional;

public interface PlaneRepository {
    Plane create(Plane plane);

    Plane update(int id, Plane plane);

    void delete(int id);

    List<Plane> getAll();

    Optional<Plane> getById(int id);
}
