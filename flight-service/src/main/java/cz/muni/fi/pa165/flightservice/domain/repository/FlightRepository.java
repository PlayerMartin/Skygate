package cz.muni.fi.pa165.flightservice.domain.repository;

import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import cz.muni.fi.pa165.shared.enums.flight.FlightStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface FlightRepository {
    List<Flight> get(SearchFilter filter);

    Optional<Flight> get(int id);

    List<Flight> getReservationConflicts(
            int aircraftId,
            int departureAirportId,
            String departureGateCode,
            int arrivalAirportId,
            String arrivalGateCode,
            List<Integer> employeeIds,
            Instant bufferedDeparture,
            Instant bufferedArrival,
            List<FlightStatus> activeStatuses);

    Optional<Flight> create(Flight flight);

    Optional<Flight> update(Flight flight);

    boolean delete(int id);
}
