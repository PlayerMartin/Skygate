package cz.muni.fi.pa165.flightservice.application.service;

import cz.muni.fi.pa165.flightservice.application.exception.FlightReservationConflictException;
import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.model.ResourceType;
import cz.muni.fi.pa165.flightservice.domain.model.ResourceUnavailability;
import cz.muni.fi.pa165.flightservice.domain.model.ResourceUnavailabilityReason;
import cz.muni.fi.pa165.flightservice.domain.repository.ResourceUnavailabilityRepository;
import cz.muni.fi.pa165.shared.enums.flight.FlightStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class ReservationService {
    private static final Duration AIRCRAFT_PREPARATION_BUFFER = Duration.ofMinutes(30);
    private static final Duration AIRCRAFT_TURNAROUND_BUFFER = Duration.ofMinutes(45);
    private static final Duration GATE_RESERVATION_WINDOW = Duration.ofMinutes(30);
    private static final Duration MANDATORY_REST_DURATION = Duration.ofHours(12);
    private static final Duration MANDATORY_REST_MIN_FLIGHT_DURATION = Duration.ofHours(8);

    private static final List<FlightStatus> RESERVATION_BLOCKING_STATUSES = List.of(
            FlightStatus.SCHEDULED,
            FlightStatus.DELAYED,
            FlightStatus.IN_PROGRESS);

    private final ResourceUnavailabilityRepository resourceUnavailabilityRepository;

    public ReservationService(ResourceUnavailabilityRepository resourceUnavailabilityRepository) {
        this.resourceUnavailabilityRepository = resourceUnavailabilityRepository;
    }

    public void validateReservationAvailability(Flight candidate) {
        if (!isReservationBlocking(candidate)) {
            return;
        }

        Integer excludedFlightId = persistedFlightIdOrNull(candidate);

        List<ResourceUnavailability> conflicts = allReservationSlots(candidate).stream()
                .flatMap(slot -> findOverlappingUnavailability(slot, excludedFlightId).stream())
                .toList();

        if (!conflicts.isEmpty()) {
            throw new FlightReservationConflictException(buildReservationConflictMessage(conflicts));
        }
    }

    public void syncReservationsForFlight(Flight flight) {
        if (flight.getId() <= 0) {
            return;
        }

        resourceUnavailabilityRepository.deleteBySourceFlightId(flight.getId());

        if (!isReservationBlocking(flight)) {
            return;
        }

        resourceUnavailabilityRepository.saveAll(allReservationSlots(flight).stream()
                .map(slot -> new ResourceUnavailability(
                        slot.resourceType(),
                        slot.resourceId(),
                        slot.startsAt(),
                        slot.endsAt(),
                        slot.reason(),
                        flight.getId()))
                .toList());
    }

    public void deleteResourceUnavailability(int flightId) {
        resourceUnavailabilityRepository.deleteBySourceFlightId(flightId);
    }

    private List<ResourceUnavailability> findOverlappingUnavailability(ReservationSlot slot, Integer excludedFlightId) {
        List<ResourceUnavailability> conflicts = resourceUnavailabilityRepository.findOverlapping(
                slot.resourceType(),
                slot.resourceId(),
                slot.startsAt(),
                slot.endsAt(),
                excludedFlightId);
        return conflicts == null ? List.of() : conflicts;
    }

    private List<ReservationSlot> allReservationSlots(Flight flight) {
        List<ReservationSlot> slots = new ArrayList<>();
        slots.addAll(flightResourceSlots(flight));
        slots.addAll(mandatoryRestSlots(flight));
        return slots;
    }

    private List<ReservationSlot> flightResourceSlots(Flight flight) {
        Instant departure = flight.getScheduledDeparture();
        Instant arrival = flight.getScheduledArrival();

        List<ReservationSlot> slots = new ArrayList<>();

        slots.add(new ReservationSlot(
                ResourceType.AIRCRAFT,
                aircraftResourceId(flight.getAircraft()),
                departure.minus(AIRCRAFT_PREPARATION_BUFFER),
                arrival.plus(AIRCRAFT_TURNAROUND_BUFFER),
                ResourceUnavailabilityReason.FLIGHT));

        slots.add(new ReservationSlot(
                ResourceType.GATE,
                gateResourceId(flight.getOrigin().getForeignId(), flight.getDepartureGateCode()),
                departure.minus(GATE_RESERVATION_WINDOW),
                departure.plus(GATE_RESERVATION_WINDOW),
                ResourceUnavailabilityReason.FLIGHT));

        slots.add(new ReservationSlot(
                ResourceType.GATE,
                gateResourceId(flight.getDestination().getForeignId(), flight.getArrivalGateCode()),
                arrival.minus(GATE_RESERVATION_WINDOW),
                arrival.plus(GATE_RESERVATION_WINDOW),
                ResourceUnavailabilityReason.FLIGHT));

        allEmployeeIds(flight).forEach(employeeId -> slots.add(new ReservationSlot(
                ResourceType.EMPLOYEE,
                employeeResourceId(employeeId),
                departure,
                arrival,
                ResourceUnavailabilityReason.FLIGHT)));

        return slots;
    }

    private List<ReservationSlot> mandatoryRestSlots(Flight flight) {
        if (!requiresMandatoryRest(flight)) {
            return List.of();
        }

        Instant startsAt = flight.getScheduledArrival();
        Instant endsAt = startsAt.plus(MANDATORY_REST_DURATION);

        return allEmployeeIds(flight).stream()
                .map(employeeId -> new ReservationSlot(
                        ResourceType.EMPLOYEE,
                        employeeResourceId(employeeId),
                        startsAt,
                        endsAt,
                        ResourceUnavailabilityReason.MANDATORY_REST))
                .toList();
    }

    private boolean requiresMandatoryRest(Flight flight) {
        return Duration.between(flight.getScheduledDeparture(), flight.getScheduledArrival())
                .compareTo(MANDATORY_REST_MIN_FLIGHT_DURATION) > 0;
    }

    private boolean isReservationBlocking(Flight flight) {
        return RESERVATION_BLOCKING_STATUSES.contains(flight.getStatus());
    }

    private Integer persistedFlightIdOrNull(Flight flight) {
        return flight.getId() > 0 ? flight.getId() : null;
    }

    private List<Integer> allEmployeeIds(Flight flight) {
        List<Integer> employeeIds = new ArrayList<>();
        employeeIds.add(flight.getPilot().getForeignId());
        employeeIds.add(flight.getCoPilot().getForeignId());
        flight.getCabinCrew().stream()
                .map(Employee::getForeignId)
                .forEach(employeeIds::add);
        return employeeIds.stream().distinct().toList();
    }

    private String buildReservationConflictMessage(List<ResourceUnavailability> conflicts) {
        Set<String> details = new LinkedHashSet<>();

        conflicts.forEach(conflict -> details.add(
                conflict.getResourceType().name().toLowerCase()
                        + " " + conflict.getResourceId()
                        + " is unavailable from " + conflict.getStartsAt()
                        + " to " + conflict.getEndsAt()
                        + " because of " + conflict.getReason()));

        if (details.isEmpty()) {
            return "Requested flight resources are already reserved by another active flight";
        }
        return "Requested flight resources are already reserved: " + String.join("; ", details);
    }

    private String aircraftResourceId(Aircraft aircraft) {
        return String.valueOf(aircraft.getForeignId());
    }

    private String employeeResourceId(int employeeId) {
        return String.valueOf(employeeId);
    }

    private String gateResourceId(int airportId, String gateCode) {
        return airportId + ":" + gateCode;
    }

    private record ReservationSlot(
            ResourceType resourceType,
            String resourceId,
            Instant startsAt,
            Instant endsAt,
            ResourceUnavailabilityReason reason) {
    }
}