package cz.muni.fi.pa165.airportservice.infrastructure.persistence;

import cz.muni.fi.pa165.airportservice.application.exception.AirportCodeAlreadyExistsException;
import cz.muni.fi.pa165.airportservice.application.exception.AirportNotFoundException;
import cz.muni.fi.pa165.airportservice.domain.model.Airport;
import cz.muni.fi.pa165.airportservice.domain.repository.AirportRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaAirportRepository implements AirportRepository {
    private final AirportJpaRepository airportJpaRepository;

    public JpaAirportRepository(AirportJpaRepository airportJpaRepository) {
        this.airportJpaRepository = airportJpaRepository;
    }

    @Override
    public Airport create(Airport airport) {
        validateUniqueAirportCode(airport, null);
        return airportJpaRepository.saveAndFlush(airport);
    }

    @Override
    public Airport update(int id, Airport airport) {
        if (airport.getId() == null) {
            throw new IllegalArgumentException("Airport id in payload must not be null");
        }

        if (id != airport.getId()) {
            throw new IllegalArgumentException("Airport id in path and payload must match");
        }

        if (!airportJpaRepository.existsById(id)) {
            throw new AirportNotFoundException("Airport with id " + id + " does not exist");
        }

        validateUniqueAirportCode(airport, id);
        return airportJpaRepository.saveAndFlush(airport);
    }

    @Override
    public void delete(int id) {
        if (!airportJpaRepository.existsById(id)) {
            throw new AirportNotFoundException("Airport with id " + id + " does not exist");
        }

        airportJpaRepository.deleteById(id);
    }

    @Override
    public List<Airport> getAll() {
        return airportJpaRepository.findAllByOrderByIdAsc();
    }

    @Override
    public Optional<Airport> getById(int id) {
        return airportJpaRepository.findById(id);
    }

    private void validateUniqueAirportCode(Airport airport, Integer currentAirportId) {
        boolean codeInUse = currentAirportId == null
                ? airportJpaRepository.existsByAirportCodeIgnoreCase(airport.getAirportCode())
                : airportJpaRepository.existsByAirportCodeIgnoreCaseAndIdNot(airport.getAirportCode(), currentAirportId);

        if (codeInUse) {
            throw new AirportCodeAlreadyExistsException(airport.getAirportCode());
        }
    }
}
