package cz.muni.fi.pa165.airportservice.infrastructure.persistence;

import cz.muni.fi.pa165.airportservice.domain.model.Airport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AirportJpaRepository extends JpaRepository<Airport, Integer> {
    List<Airport> findAllByOrderByIdAsc();

    boolean existsByAirportCodeIgnoreCase(String airportCode);

    boolean existsByAirportCodeIgnoreCaseAndIdNot(String airportCode, Integer id);
}
