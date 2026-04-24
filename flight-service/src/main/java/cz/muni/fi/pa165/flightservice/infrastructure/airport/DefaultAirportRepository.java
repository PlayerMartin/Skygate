package cz.muni.fi.pa165.flightservice.infrastructure.airport;

import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.repository.AirportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DefaultAirportRepository implements AirportRepository {
    private final AirportJpaRepository airportJpaRepository;

    @Autowired
    public DefaultAirportRepository(AirportJpaRepository airportJpaRepository) {
        this.airportJpaRepository = airportJpaRepository;
    }

    @Override
    public List<Airport> get() {
        return airportJpaRepository.get();
    }

    @Override
    public Optional<Airport> getByForeignId(int id) {
        return airportJpaRepository.getByForeignId(id);
    }

    @Override
    public Optional<Airport> create(Airport airport) {
        if (airport == null) {
            return Optional.empty();
        }
        return Optional.of(airportJpaRepository.create(airport));
    }

    @Override
    public Optional<Airport> update(Airport airport) {
        if (airport == null) {
            return Optional.empty();
        }
        return Optional.of(airportJpaRepository.update(airport));
    }

    @Override
    public boolean delete(int id) {
        return airportJpaRepository.delete(id);
    }
}
