package cz.muni.fi.pa165.planeservice.domain.repository;

import cz.muni.fi.pa165.planeservice.domain.model.PlaneModel;

import java.util.List;
import java.util.Optional;

public interface PlaneModelRepository {
    PlaneModel create(PlaneModel model);

    PlaneModel update(PlaneModel model);

    void delete(int id);

    List<PlaneModel> getAll();

    Optional<PlaneModel> getById(int id);

    List<PlaneModel> findByManufacturer(String manufacturer);
}
