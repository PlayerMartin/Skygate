package cz.muni.fi.pa165.flightservice.domain.model;

import cz.muni.fi.pa165.shared.enums.flight.FlightStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.*;

@Entity
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@Table(name = "flight")
public class Flight {
    @Getter(lombok.AccessLevel.NONE)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "flight_cabin_crew",
            joinColumns = @JoinColumn(name = "flight_id"),
            inverseJoinColumns = @JoinColumn(name = "employee_id")
    )
    private List<Employee> cabinCrew = new ArrayList<>();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "captain_id", nullable = false)
    private Employee captain;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "co_pilot_id", nullable = false)
    private Employee coPilot;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "src_airport_id", nullable = false)
    private Airport origin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dst_airport_id", nullable = false)
    private Airport destination;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aircraft_id", nullable = false)
    private Aircraft aircraft;

    @Column(name = "gate_code", nullable = false)
    private String gateCode;

    @Column(name = "scheduled_departure", nullable = false)
    private Instant scheduledDeparture;

    @Column(name = "scheduled_arrival", nullable = false)
    private Instant scheduledArrival;

    @Column(name = "actual_departure")
    private Instant actualDeparture;

    @Column(name = "actual_arrival")
    private Instant actualArrival;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private FlightStatus status;

    @Column(nullable = false)
    private int passangerCount;

    public Flight(
            Airport origin,
            Airport destination,
            String gateCode,
            Instant scheduledDeparture,
            Instant scheduledArrival,
            Aircraft aircraft,
            Employee captain,
            Employee coPilot,
            List<Employee> cabinCrew) {
        Objects.requireNonNull(origin, "Origin airport is required");
        Objects.requireNonNull(destination, "Destination airport is required");
        Objects.requireNonNull(aircraft, "Aircraft is required");
        Objects.requireNonNull(captain, "Captain is required");
        Objects.requireNonNull(coPilot, "Co-pilot is required");
        Objects.requireNonNull(gateCode, "Gate code is required");
        Objects.requireNonNull(scheduledDeparture, "Scheduled departure is required");
        Objects.requireNonNull(scheduledArrival, "Scheduled arrival is required");
        Objects.requireNonNull(cabinCrew, "Cabin crew is required");
        if (cabinCrew.stream().noneMatch(Objects::nonNull))
            throw new IllegalArgumentException("Cabin crew must have at least one non-null member");
        if (!scheduledArrival.isAfter(scheduledDeparture))
            throw new IllegalArgumentException("Arrival must be after departure");

        this.id = 0;
        this.passangerCount = 0;
        this.captain = captain;
        this.coPilot = coPilot;
        this.origin = origin;
        this.destination = destination;
        this.gateCode = gateCode;
        this.scheduledDeparture = scheduledDeparture;
        this.scheduledArrival = scheduledArrival;
        this.aircraft = aircraft;
        this.status = FlightStatus.SCHEDULED;
        cabinCrew.stream()
                .filter(Objects::nonNull)
                .forEach(this.cabinCrew::add);
    }

    public void setCaptain(Employee captain) {
        requireStatus(FlightStatus.SCHEDULED, FlightStatus.DELAYED);
        this.captain = captain;
    }

    public void setCoPilot(Employee coPilot) {
        requireStatus(FlightStatus.SCHEDULED, FlightStatus.DELAYED);
        this.coPilot = coPilot;
    }

    public void depart(Instant at, int passangerCount) {
        requireStatus(FlightStatus.SCHEDULED, FlightStatus.DELAYED);
        if (passangerCount > aircraft.getCapacity())
            throw new IllegalArgumentException("Passanger count cannot be larger than plane capacity");
    
        this.actualDeparture = Objects.requireNonNull(at);
        this.status = FlightStatus.IN_PROGRESS;
        this.passangerCount = passangerCount;
    }

    public void delay() {
        requireStatus(FlightStatus.SCHEDULED);
        this.status = FlightStatus.DELAYED;
    }

    public void complete(Instant at) {
        requireStatus(FlightStatus.IN_PROGRESS);
        this.actualArrival = Objects.requireNonNull(at);
        this.status = FlightStatus.COMPLETED;
    }

    public void cancel() {
        requireStatus(FlightStatus.SCHEDULED, FlightStatus.DELAYED);
        this.status = FlightStatus.CANCELLED;
    }

    public void setOrigin(Airport origin) {
        requireStatus(FlightStatus.SCHEDULED);
        this.origin = origin;
    }

    public void setDestination(Airport destination) {
        requireStatus(FlightStatus.SCHEDULED);
        this.destination = destination;
    }

    public void setGateCode(String gateCode) {
        requireStatus(FlightStatus.SCHEDULED, FlightStatus.DELAYED);
        this.gateCode = gateCode;
    }

    public ZonedDateTime localActualArrival() {
        if (actualArrival == null)
            return null;
        return actualArrival.atZone(destination.getTimeZoneId());
    }

    public void addCabinCrew(Employee employee) {
        requireStatus(FlightStatus.SCHEDULED, FlightStatus.DELAYED);
        if (!cabinCrew.contains(employee))
            cabinCrew.add(employee);
    }

    public void removeCabinCrew(Employee employee) {
        requireStatus(FlightStatus.SCHEDULED, FlightStatus.DELAYED);
        cabinCrew.remove(employee);
    }

    public List<Employee> getCabinCrew() {
        return Collections.unmodifiableList(cabinCrew);
    }

    public void reassignAircraft(Aircraft aircraft) {
        requireStatus(FlightStatus.SCHEDULED, FlightStatus.DELAYED);
        this.aircraft = aircraft;
    }

    private void requireStatus(FlightStatus... allowed) {
        for (FlightStatus s : allowed)
            if (this.status == s)
                return;
        throw new IllegalStateException(
                "Operation not allowed in status " + status + ". Allowed: " + Arrays.toString(allowed));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Flight))
            return false;
        return id == ((Flight) o).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "Flight[" + id + " " + status + "]";
    }
}