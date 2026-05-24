package cz.muni.fi.pa165.flightservice.domain.model;

import cz.muni.fi.pa165.shared.enums.employee.Role;
import cz.muni.fi.pa165.shared.enums.flight.FlightStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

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
    private final List<Employee> cabinCrew = new ArrayList<>();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pilot_id", nullable = false)
    private Employee pilot;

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

    @Column(name = "departure_gate_code", nullable = false)
    private String departureGateCode;

    @Column(name = "arrival_gate_code", nullable = false)
    private String arrivalGateCode;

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
    private int passengerCount;

    public Flight(
            Airport origin,
            Airport destination,
            String departureGateCode,
            String arrivalGateCode,
            Instant scheduledDeparture,
            Aircraft aircraft,
            Employee pilot,
            Employee coPilot,
            List<Employee> cabinCrew) {
        Objects.requireNonNull(origin, "Origin airport is required");
        Objects.requireNonNull(destination, "Destination airport is required");
        Objects.requireNonNull(aircraft, "Aircraft is required");
        Objects.requireNonNull(pilot, "Captain is required");
        Objects.requireNonNull(coPilot, "Co-pilot is required");
        Objects.requireNonNull(departureGateCode, "Departure gate code is required");
        Objects.requireNonNull(arrivalGateCode, "Arrival gate code is required");
        Objects.requireNonNull(scheduledDeparture, "Scheduled departure is required");
        Objects.requireNonNull(cabinCrew, "Cabin crew is required");

        if (cabinCrew.stream().noneMatch(Objects::nonNull)) {
            throw new IllegalArgumentException("Cabin crew must have at least one non-null member");
        }

        requireRole(pilot, Role.PILOT, "Pilot");
        requireRole(coPilot, Role.PILOT, "Co-pilot");
        cabinCrew.stream().filter(Objects::nonNull)
                .forEach(e -> requireRole(e, Role.FLIGHT_ATTENDANT, "Cabin crew"));
        requireGateExists(origin, departureGateCode, "Departure gate");
        requireGateExists(destination, arrivalGateCode, "Arrival gate");

        this.id = 0;
        this.passengerCount = 0;
        this.pilot = pilot;
        this.coPilot = coPilot;
        this.origin = origin;
        this.destination = destination;
        this.departureGateCode = departureGateCode;
        this.arrivalGateCode = arrivalGateCode;
        this.scheduledDeparture = scheduledDeparture;
        this.scheduledArrival = calculateScheduledArrival(origin, destination, aircraft, scheduledDeparture);
        this.aircraft = aircraft;
        this.status = FlightStatus.SCHEDULED;
        cabinCrew.stream()
                .filter(Objects::nonNull)
                .forEach(this.cabinCrew::add);
    }

    public static FlightBuilder builder() {
        return new FlightBuilder();
    }

    public void setPilot(Employee pilot) {
        requireStatus(FlightStatus.SCHEDULED, FlightStatus.DELAYED);
        requireRole(pilot, Role.PILOT, "Pilot");
        this.pilot = pilot;
    }

    public void setCoPilot(Employee coPilot) {
        requireStatus(FlightStatus.SCHEDULED, FlightStatus.DELAYED);
        requireRole(coPilot, Role.PILOT, "Co-pilot");
        this.coPilot = coPilot;
    }

    public void depart(Instant at, int passengerCount) {
        requireStatus(FlightStatus.SCHEDULED, FlightStatus.DELAYED);
        if (passengerCount > aircraft.getCapacity()) {
            throw new IllegalArgumentException("Passenger count cannot be larger than plane capacity");
        }

        this.actualDeparture = Objects.requireNonNull(at);
        this.status = FlightStatus.IN_PROGRESS;
        this.passengerCount = passengerCount;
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

    public void setOrigin(Airport origin, String departureGateCode) {
        requireStatus(FlightStatus.SCHEDULED);
        Objects.requireNonNull(origin, "Origin airport is required");
        Objects.requireNonNull(departureGateCode, "Departure gate code is required");
        requireGateExists(origin, departureGateCode, "Departure gate");

        Instant recalculatedArrival = calculateScheduledArrival(
                origin,
                this.destination,
                this.aircraft,
                this.scheduledDeparture);

        this.origin = origin;
        this.departureGateCode = departureGateCode;
        this.scheduledArrival = recalculatedArrival;
    }

    public void setDestination(Airport destination, String arrivalGateCode) {
        requireStatus(FlightStatus.SCHEDULED);
        Objects.requireNonNull(destination, "Destination airport is required");
        Objects.requireNonNull(arrivalGateCode, "Arrival gate code is required");
        requireGateExists(destination, arrivalGateCode, "Arrival gate");

        Instant recalculatedArrival = calculateScheduledArrival(
                this.origin,
                destination,
                this.aircraft,
                this.scheduledDeparture);

        this.destination = destination;
        this.arrivalGateCode = arrivalGateCode;
        this.scheduledArrival = recalculatedArrival;
    }

    public void addCabinCrew(Employee employee) {
        requireStatus(FlightStatus.SCHEDULED, FlightStatus.DELAYED);
        requireRole(employee, Role.FLIGHT_ATTENDANT, "Cabin crew");
        if (!cabinCrew.contains(employee)) {
            cabinCrew.add(employee);
        }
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
        Objects.requireNonNull(aircraft, "Aircraft is required");

        Instant recalculatedArrival = calculateScheduledArrival(
                this.origin,
                this.destination,
                aircraft,
                this.scheduledDeparture);

        this.aircraft = aircraft;
        this.scheduledArrival = recalculatedArrival;
    }

    private static Instant calculateScheduledArrival(
            Airport origin,
            Airport destination,
            Aircraft aircraft,
            Instant scheduledDeparture) {
        double distance = origin.distanceTo(destination);

        if (distance > aircraft.getRangeKm()) {
            throw new IllegalArgumentException(
                    "Flight distance (%.2f km) exceeds aircraft range (%d km)"
                            .formatted(distance, aircraft.getRangeKm()));
        }

        long flightTimeMillis = (long) ((distance / aircraft.getSpeed()) * 3600 * 1000);
        return scheduledDeparture.plusMillis(flightTimeMillis);
    }

    private static void requireRole(Employee employee, Role expected, String label) {
        if (employee.getRole() != expected) {
            throw new IllegalArgumentException(label + " must have role " + expected + " but was " + employee.getRole());
        }
    }

    private static void requireGateExists(Airport airport, String gateCode, String label) {
        boolean exists = airport.getGates().stream()
                .anyMatch(g -> g.getCode().equals(gateCode));
        if (!exists) {
            throw new IllegalArgumentException(label + " '" + gateCode + "' does not exist at airport " + airport.getForeignId());
        }
    }

    private void requireStatus(FlightStatus... allowed) {
        for (FlightStatus s : allowed) {
            if (this.status == s) {
                return;
            }
        }
        throw new IllegalStateException(
                "Operation not allowed in status " + status + ". Allowed: " + Arrays.toString(allowed));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Flight)) {
            return false;
        }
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

    public static class FlightBuilder {
        private Airport origin;
        private Airport destination;
        private String departureGateCode;
        private String arrivalGateCode;
        private Instant scheduledDeparture;
        private Aircraft aircraft;
        private Employee pilot;
        private Employee coPilot;
        private List<Employee> cabinCrew;

        public FlightBuilder origin(Airport origin) {
            this.origin = origin;
            return this;
        }

        public FlightBuilder destination(Airport destination) {
            this.destination = destination;
            return this;
        }

        public FlightBuilder departureGateCode(String departureGateCode) {
            this.departureGateCode = departureGateCode;
            return this;
        }

        public FlightBuilder arrivalGateCode(String arrivalGateCode) {
            this.arrivalGateCode = arrivalGateCode;
            return this;
        }

        public FlightBuilder scheduledDeparture(Instant departure) {
            this.scheduledDeparture = departure;
            return this;
        }

        public FlightBuilder aircraft(Aircraft aircraft) {
            this.aircraft = aircraft;
            return this;
        }

        public FlightBuilder withCrew(Employee pilot, Employee coPilot, List<Employee> cabinCrew) {
            this.pilot = pilot;
            this.coPilot = coPilot;
            this.cabinCrew = cabinCrew;
            return this;
        }

        public Flight build() {
            return new Flight(
                    origin,
                    destination,
                    departureGateCode,
                    arrivalGateCode,
                    scheduledDeparture,
                    aircraft,
                    pilot,
                    coPilot,
                    cabinCrew != null ? cabinCrew : Collections.emptyList()
            );
        }
    }
}