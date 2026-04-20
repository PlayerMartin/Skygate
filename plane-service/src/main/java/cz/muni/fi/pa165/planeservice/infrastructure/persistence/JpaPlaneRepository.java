package cz.muni.fi.pa165.planeservice.infrastructure.persistence;

import cz.muni.fi.pa165.planeservice.domain.model.Plane;
import cz.muni.fi.pa165.planeservice.domain.repository.PlaneRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaPlaneRepository implements PlaneRepository {
    private final PlaneJpaRepository jpa;

    public JpaPlaneRepository(PlaneJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Plane create(Plane plane) {
        return jpa.save(plane);
    }

    @Override
    public Plane update(Plane plane) {
        return jpa.save(plane);
    }

    @Override
    public void delete(int id) {
        jpa.deleteById(id);
    }

    @Override
    public List<Plane> getAll() {
        return jpa.findAllByOrderByIdAsc();
    }

    @Override
    public Optional<Plane> getById(int id) {
        return jpa.findById(id);
    }
}
