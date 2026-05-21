package cz.muni.fi.pa165.flightservice.infrastructure.flight;

import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.repository.FlightRepository;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import cz.muni.fi.pa165.shared.enums.flight.FlightStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public class DefaultFlightRepository implements FlightRepository {
    private final FlightJpaRepository flightJpaRepository;

    @Autowired
    public DefaultFlightRepository(FlightJpaRepository flightJpaRepository) {
        this.flightJpaRepository = flightJpaRepository;
    }

    @Override
    public List<Flight> get(SearchFilter filter) {
        return flightJpaRepository.get(filter);
    }

    @Override
    public Optional<Flight> get(int id) {
        return flightJpaRepository.get(id);
    }

    @Override
    public List<Flight> getReservationConflicts(
            int aircraftId,
            int departureAirportId,
            String departureGateCode,
            int arrivalAirportId,
            String arrivalGateCode,
            List<Integer> employeeIds,
            Instant bufferedDeparture,
            Instant bufferedArrival,
            List<FlightStatus> activeStatuses) {
        return flightJpaRepository.findReservationConflicts(
                aircraftId,
                departureAirportId,
                departureGateCode,
                arrivalAirportId,
                arrivalGateCode,
                employeeIds,
                bufferedDeparture,
                bufferedArrival,
                activeStatuses);
    }

    @Override
    public Optional<Flight> create(Flight flight) {
        if (flight == null)
            return Optional.empty();
        return Optional.of(flightJpaRepository.create(flight));
    }

    @Override
    public Optional<Flight> update(Flight flight) {
        if (flight == null)
            return Optional.empty();
        return Optional.of(flightJpaRepository.update(flight));
    }

    @Override
    public boolean delete(int id) {
        return flightJpaRepository.delete(id);
    }
}
