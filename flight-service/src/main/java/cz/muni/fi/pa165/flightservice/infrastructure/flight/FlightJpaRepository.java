package cz.muni.fi.pa165.flightservice.infrastructure.flight;

import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import cz.muni.fi.pa165.shared.enums.flight.FlightStatus;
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
            "LEFT JOIN FETCH f.cabinCrew " +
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
            "LEFT JOIN FETCH f.aircraft " +
            "LEFT JOIN FETCH f.cabinCrew")
    List<Flight> findAllWithAssociations();

    @Query("SELECT f FROM Flight f " +
            "LEFT JOIN FETCH f.pilot " +
            "LEFT JOIN FETCH f.coPilot " +
            "LEFT JOIN FETCH f.origin " +
            "LEFT JOIN FETCH f.destination " +
            "LEFT JOIN FETCH f.aircraft " +
            "LEFT JOIN FETCH f.cabinCrew " +
            "WHERE f.id = :id")
    Optional<Flight> findByIdWithAssociations(@Param("id") int id);

    @Query("SELECT DISTINCT f FROM Flight f " +
            "LEFT JOIN f.cabinCrew crew " +
            "WHERE f.status IN :activeStatuses AND " +
            "f.scheduledDeparture < :bufferedArrival AND " +
            "f.scheduledArrival > :bufferedDeparture AND " +
            "(" +
            "f.aircraft.foreignId = :aircraftId OR " +
            "(f.origin.foreignId = :departureAirportId AND f.departureGateCode = :departureGateCode) OR " +
            "(f.destination.foreignId = :departureAirportId AND f.arrivalGateCode = :departureGateCode) OR " +
            "(f.origin.foreignId = :arrivalAirportId AND f.departureGateCode = :arrivalGateCode) OR " +
            "(f.destination.foreignId = :arrivalAirportId AND f.arrivalGateCode = :arrivalGateCode) OR " +
            "f.pilot.foreignId IN :employeeIds OR " +
            "f.coPilot.foreignId IN :employeeIds OR " +
            "crew.foreignId IN :employeeIds" +
            ")")
    List<Flight> findReservationConflicts(
            @Param("aircraftId") int aircraftId,
            @Param("departureAirportId") int departureAirportId,
            @Param("departureGateCode") String departureGateCode,
            @Param("arrivalAirportId") int arrivalAirportId,
            @Param("arrivalGateCode") String arrivalGateCode,
            @Param("employeeIds") List<Integer> employeeIds,
            @Param("bufferedDeparture") Instant bufferedDeparture,
            @Param("bufferedArrival") Instant bufferedArrival,
            @Param("activeStatuses") List<FlightStatus> activeStatuses);

    default List<Flight> get(SearchFilter filter) {
        if (filter == null)
            return findAllWithAssociations();

        return findByFilter(
                filter.getAircraftID(),
                filter.getOriginAirportID(),
                filter.getDestinationAirportID(),
                filter.getDepartureTime(),
                filter.getArrivalTime());
    }

    default Optional<Flight> get(int id) {
        return findByIdWithAssociations(id);
    }

    default Flight create(Flight flight) {
        Flight saved = save(flight);
        return findByIdWithAssociations(saved.getId())
                .orElseThrow();
    }

    default Flight update(Flight flight) {
        if (!existsById(flight.getId()))
            throw new EntityNotFoundException("Flight not found with id: " + flight.getId());
        Flight saved = save(flight);
        return findByIdWithAssociations(saved.getId())
                .orElseThrow();
    }

    default boolean delete(int id) {
        if (!existsById(id))
            return false;
        deleteById(id);
        return true;
    }
}
