package cz.muni.fi.pa165.flightservice.infrastructure.aircraft;

import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import cz.muni.fi.pa165.flightservice.domain.repository.AircraftRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DefaultAircraftRepository implements AircraftRepository {
    private final AircraftJpaRepository aircraftJpaRepository;

    @Autowired
    public DefaultAircraftRepository(AircraftJpaRepository aircraftJpaRepository) {
        this.aircraftJpaRepository = aircraftJpaRepository;
    }

    @Override
    public List<Aircraft> get() {
        return aircraftJpaRepository.get();
    }

    @Override
    public Optional<Aircraft> getByForeignId(int id) {
        return aircraftJpaRepository.getByForeignId(id);
    }

    @Override
    public Optional<Aircraft> create(Aircraft aircraft) {
        if (aircraft == null) {
            return Optional.empty();
        }
        return Optional.of(aircraftJpaRepository.create(aircraft));
    }

    @Override
    public Optional<Aircraft> update(Aircraft aircraft) {
        if (aircraft == null) {
            return Optional.empty();
        }
        return Optional.of(aircraftJpaRepository.update(aircraft));
    }

    @Override
    public boolean delete(int id) {
        return aircraftJpaRepository.delete(id);
    }
}
