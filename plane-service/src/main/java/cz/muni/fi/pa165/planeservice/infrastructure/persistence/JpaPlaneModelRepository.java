package cz.muni.fi.pa165.planeservice.infrastructure.persistence;

import cz.muni.fi.pa165.planeservice.domain.model.PlaneModel;
import cz.muni.fi.pa165.planeservice.domain.repository.PlaneModelRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaPlaneModelRepository implements PlaneModelRepository {
    private final PlaneModelJpaRepository jpa;

    public JpaPlaneModelRepository(PlaneModelJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public PlaneModel create(PlaneModel model) {
        return jpa.save(model);
    }

    @Override
    public PlaneModel update(PlaneModel model) {
        return jpa.save(model);
    }

    @Override
    public void delete(int id) {
        jpa.deleteById(id);
    }

    @Override
    public List<PlaneModel> getAll() {
        return jpa.findAllByOrderByIdAsc();
    }

    @Override
    public Optional<PlaneModel> getById(int id) {
        return jpa.findById(id);
    }

    @Override
    public List<PlaneModel> findByManufacturer(String manufacturer) {
        return jpa.findByManufacturerIgnoreCase(manufacturer);
    }
}
