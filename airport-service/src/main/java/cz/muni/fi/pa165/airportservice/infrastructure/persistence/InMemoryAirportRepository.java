package cz.muni.fi.pa165.airportservice.infrastructure.persistence;

import cz.muni.fi.pa165.airportservice.domain.model.Airport;
import cz.muni.fi.pa165.airportservice.domain.repository.AirportRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryAirportRepository implements AirportRepository {
    private final AirportSeeder airportSeeder;

    public InMemoryAirportRepository(AirportSeeder airportSeeder) {
        this.airportSeeder = airportSeeder;
    }

    @Override
    public Airport create(Airport airport) {
        return airportSeeder.create(airport);
    }

    @Override
    public Airport update(int id, Airport airport) {
        return airportSeeder.update(id, airport);
    }

    @Override
    public void delete(int id) {
        airportSeeder.delete(id);
    }

    @Override
    public List<Airport> getAll() {
        return airportSeeder.getAll();
    }

    @Override
    public Optional<Airport> getById(int id) {
        return airportSeeder.getById(id);
    }
}
