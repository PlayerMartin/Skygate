package cz.muni.fi.pa165.flightservice.infrastructure.flight;

import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface FlightJpaRepository extends JpaRepository<Flight, Integer> {

    @Query("SELECT f FROM Flight f " +
            "LEFT JOIN FETCH f.pilot " +
            "LEFT JOIN FETCH f.coPilot " +
            "LEFT JOIN FETCH f.origin " +
            "LEFT JOIN FETCH f.destination " +
            "LEFT JOIN FETCH f.aircraft " +
            "WHERE " +
            "(:aircraftId IS NULL OR f.aircraft.foreignId = :aircraftId) AND " +
            "(:originId IS NULL OR f.origin.foreignId = :originId) AND " +
            "(:destinationId IS NULL OR f.destination.foreignId = :destinationId) AND " +
            "(cast(:departureTime as java.time.Instant) IS NULL OR f.scheduledDeparture >= :departureTime) AND " +
            "(cast(:arrivalTime as java.time.Instant) IS NULL OR f.scheduledArrival <= :arrivalTime)")
    List<Flight> findByFilter(
            @Param("aircraftId") Integer aircraftId,
            @Param("originId") Integer originId,
            @Param("destinationId") Integer destinationId,
            @Param("departureTime") Instant departureTime,
            @Param("arrivalTime") Instant arrivalTime);

    @Query("SELECT f FROM Flight f " +
            "LEFT JOIN FETCH f.pilot " +
            "LEFT JOIN FETCH f.coPilot " +
            "LEFT JOIN FETCH f.origin " +
            "LEFT JOIN FETCH f.destination " +
            "LEFT JOIN FETCH f.aircraft")
    List<Flight> findAllWithAssociations();

    @Query("SELECT f FROM Flight f " +
            "LEFT JOIN FETCH f.pilot " +
            "LEFT JOIN FETCH f.coPilot " +
            "LEFT JOIN FETCH f.origin " +
            "LEFT JOIN FETCH f.destination " +
            "LEFT JOIN FETCH f.aircraft " +
            "WHERE f.id = :id")
    Optional<Flight> findByIdWithAssociations(@Param("id") int id);

    @Query("SELECT f FROM Flight f LEFT JOIN FETCH f.cabinCrew WHERE f.id = :id")
    Optional<Flight> findWithCabinCrewById(@Param("id") int id);

    @Query("SELECT DISTINCT f FROM Flight f LEFT JOIN FETCH f.cabinCrew WHERE f IN :flights")
    List<Flight> findWithCabinCrewIn(@Param("flights") List<Flight> flights);

    default List<Flight> get(SearchFilter filter) {
        List<Flight> flights;
        if (filter == null) {
            flights = findAllWithAssociations();
        } else {
            flights = findByFilter(
                    filter.getAircraftID(),
                    filter.getOriginAirportID(),
                    filter.getDestinationAirportID(),
                    filter.getDepartureTime(),
                    filter.getArrivalTime()
            );
        }
        if (!flights.isEmpty())
            findWithCabinCrewIn(flights);
        return flights;
    }

    default Optional<Flight> get(int id) {
        return findByIdWithAssociations(id)
                .map(f -> { findWithCabinCrewById(f.getId()); return f; });
    }

    default Flight create(Flight flight) {
        Flight saved = save(flight);
        Flight result = findByIdWithAssociations(saved.getId()).orElseThrow();
        findWithCabinCrewById(result.getId());
        return result;
    }

    default Flight update(Flight flight) {
        if (!existsById(flight.getId()))
            throw new EntityNotFoundException("Flight not found with id: " + flight.getId());
        Flight saved = save(flight);
        Flight result = findByIdWithAssociations(saved.getId()).orElseThrow();
        findWithCabinCrewById(result.getId());
        return result;
    }

    default boolean delete(int id) {
        if (!existsById(id))
            return false;
        deleteById(id);
        return true;
    }
}
