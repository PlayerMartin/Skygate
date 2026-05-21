package cz.muni.fi.pa165.flightservice.infrastructure.airport;

import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AirportJpaRepository extends JpaRepository<Airport, Integer> {
    @Query("SELECT a FROM Airport a LEFT JOIN FETCH a.gates WHERE a.foreignId = :foreignId")
    Optional<Airport> findByForeignId(@Param("foreignId") int foreignId);

    default List<Airport> get() {
        return findAll();
    }

    default Optional<Airport> getByForeignId(int id) {
        return findByForeignId(id);
    }

    default Airport create(Airport airport) {
        return save(airport);
    }

    default Airport update(Airport airport) {
        if (!existsById(airport.getId())) {
            throw new EntityNotFoundException("Airport not found with id: " + airport.getId());
        }
        return save(airport);
    }

    default boolean delete(int id) {
        if (!existsById(id)) {
            return false;
        }
        deleteById(id);
        return true;
    }
}
