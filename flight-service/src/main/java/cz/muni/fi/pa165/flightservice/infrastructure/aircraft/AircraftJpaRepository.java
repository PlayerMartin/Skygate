package cz.muni.fi.pa165.flightservice.infrastructure.aircraft;

import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AircraftJpaRepository extends JpaRepository<Aircraft, Integer> {
    Optional<Aircraft> findByForeignId(int foreignId);

    default List<Aircraft> get() {
        return findAll();
    }

    default Optional<Aircraft> getByForeignId(int id) {
        return findByForeignId(id);
    }

    default Aircraft create(Aircraft aircraft) {
        return save(aircraft);
    }

    default Aircraft update(Aircraft aircraft) {
        if (!existsById(aircraft.getId())) {
            throw new EntityNotFoundException("Aircraft not found with id: " + aircraft.getId());
        }
        return save(aircraft);
    }

    default boolean delete(int id) {
        if (!existsById(id)) {
            return false;
        }
        deleteById(id);
        return true;
    }
}
