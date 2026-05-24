package cz.muni.fi.pa165.flightservice.application.facade;

import cz.muni.fi.pa165.flightservice.application.dto.FlightCreateDTO;
import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.application.mapper.FlightEventMapper;
import cz.muni.fi.pa165.flightservice.application.mapper.FlightMapper;
import cz.muni.fi.pa165.flightservice.application.messaging.FlightEventPublisher;
import cz.muni.fi.pa165.flightservice.application.service.FlightService;
import cz.muni.fi.pa165.flightservice.application.service.ReservationService;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

@Service
@Transactional
public class FlightFacade {
    private final FlightService flightService;
    private final ReservationService reservationService;
    private final FlightEventPublisher eventPublisher;

    public FlightFacade(
            FlightService flightService,
            ReservationService reservationService,
            FlightEventPublisher eventPublisher) {
        this.flightService = flightService;
        this.reservationService = reservationService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public List<FlightDTO> get(SearchFilter filter) {
        return flightService.get(filter);
    }

    @Transactional(readOnly = true)
    public Optional<FlightDTO> get(int id) {
        return flightService.get(id);
    }

    public FlightDTO create(FlightCreateDTO createDto) {
        Flight created = flightService.create(createDto);
        reservationService.reserveResourcesFor(created);
        eventPublisher.publishFlightCreated(FlightEventMapper.toCreatedEvent(created));
        return FlightMapper.toDto(created);
    }

    public Optional<FlightDTO> depart(int id, int passengerCount) {
        return executeFlightUpdate(() -> flightService.depart(id, passengerCount));
    }

    public Optional<FlightDTO> delay(int id) {
        return executeFlightUpdate(() -> flightService.delay(id));
    }

    public Optional<FlightDTO> complete(int id) {
        return executeFlightUpdate(() -> flightService.complete(id));
    }

    public Optional<FlightDTO> cancel(int id) {
        return executeFlightUpdate(() -> flightService.cancel(id));
    }

    public Optional<FlightDTO> setPilot(int id, int pilotId) {
        return executeFlightUpdate(() -> flightService.setPilot(id, pilotId));
    }

    public Optional<FlightDTO> setCoPilot(int id, int coPilotId) {
        return executeFlightUpdate(() -> flightService.setCoPilot(id, coPilotId));
    }

    public Optional<FlightDTO> addCabinCrew(int id, List<Integer> cabinCrewIds) {
        return executeFlightUpdate(() -> flightService.addCabinCrew(id, cabinCrewIds));
    }

    public Optional<FlightDTO> removeCabinCrew(int id, List<Integer> cabinCrewIds) {
        return executeFlightUpdate(() -> flightService.removeCabinCrew(id, cabinCrewIds));
    }

    public Optional<FlightDTO> reassignAircraft(int id, int aircraftId) {
        return executeFlightUpdate(() -> flightService.reassignAircraft(id, aircraftId));
    }

    public Optional<FlightDTO> setOrigin(int id, int originId, String departureGateCode) {
        return executeFlightUpdate(() -> flightService.setOrigin(id, originId, departureGateCode));
    }

    public Optional<FlightDTO> setDestination(int id, int destinationId, String arrivalGateCode) {
        return executeFlightUpdate(() -> flightService.setDestination(id, destinationId, arrivalGateCode));
    }

    public boolean delete(int id) {
        boolean deleted = flightService.delete(id);
        if (deleted) {
            reservationService.releaseResourcesForFlight(id);
        }
        return deleted;
    }

    private Optional<FlightDTO> executeFlightUpdate(Supplier<Optional<Flight>> flightUpdate) {
        return flightUpdate.get()
                .map(flight -> {
                    reservationService.reserveResourcesFor(flight);
                    eventPublisher.publishFlightUpdated(FlightEventMapper.toUpdatedEvent(flight));
                    return FlightMapper.toDto(flight);
                });
    }
}