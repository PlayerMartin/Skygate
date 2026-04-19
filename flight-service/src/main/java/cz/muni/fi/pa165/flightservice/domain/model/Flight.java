package cz.muni.fi.pa165.flightservice.domain.model;

import cz.muni.fi.pa165.flightservice.domain.utils.FlightStatus;
import lombok.Getter;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;

@Getter
public class Flight {
    @Getter(lombok.AccessLevel.NONE)
    private final List<Integer> cabinCrewIds = new ArrayList<>();
    private int id;
    private int captainId;
    private int firstOfficerId;
    private Airport origin;
    private Airport destination;
    private String gateCode;
    private Instant scheduledDeparture;
    private Instant scheduledArrival;
    private Instant actualDeparture;
    private Instant actualArrival;
    private FlightStatus status;
    private int aircraftId;

//	TODO verify that external entities exist, facade

    public Flight(
            Airport origin,
            Airport destination,
            String gateCode,
            Instant scheduledDeparture,
            Instant scheduledArrival,
            int aircraftId,
            int captainId,
            int firstOfficerId,
            List<Integer> cabinCrewIds
    ) {
        Objects.requireNonNull(origin, "Origin airport is required");
        Objects.requireNonNull(destination, "Destination airport is required");
        Objects.requireNonNull(gateCode, "Gate code is required");
        Objects.requireNonNull(scheduledDeparture, "Scheduled departure is required");
        Objects.requireNonNull(scheduledArrival, "Scheduled arrival is required");
        if (!scheduledArrival.isAfter(scheduledDeparture))
            throw new IllegalArgumentException("Arrival must be after departure");

        this.id = 0;
        this.captainId = captainId;
        this.firstOfficerId = firstOfficerId;
        this.origin = origin;
        this.destination = destination;
        this.gateCode = gateCode;
        this.scheduledDeparture = scheduledDeparture;
        this.scheduledArrival = scheduledArrival;
        this.aircraftId = aircraftId;
        this.status = FlightStatus.SCHEDULED;
        cabinCrewIds.forEach(id -> {
            if (id != null) this.cabinCrewIds.add(id);
        });
    }

    public void setCaptainId(int captainId) {
        requireStatus(FlightStatus.SCHEDULED, FlightStatus.DELAYED);
        this.captainId = captainId;
    }

    public void setFirstOfficerId(int firstOfficerId) {
        requireStatus(FlightStatus.SCHEDULED, FlightStatus.DELAYED);
        this.firstOfficerId = firstOfficerId;
    }

    public void depart(Instant at) {
        requireStatus(FlightStatus.SCHEDULED, FlightStatus.DELAYED);
        this.actualDeparture = Objects.requireNonNull(at);
        this.status = FlightStatus.IN_PROGRESS;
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

    public void setOrigin(int airportId) {
        requireStatus(FlightStatus.SCHEDULED);
//		TODO create Flight->Airport relation in ORM
        this.origin = new Airport(
                airportId,
                "PRG",
                "Václav Havel Airport Prague",
                "Prague",
                "Czech Republic",
                ZoneId.of("Europe/Prague")
        );
    }

    public void setDestination(int destinationId) {
        requireStatus(FlightStatus.SCHEDULED);
//		TODO create Flight->Airport relation in ORM
        this.destination = new Airport(
                destinationId,
                "JFK",
                "John F. Kennedy International Airport",
                "New York",
                "United States",
                ZoneId.of("America/New_York")
        );
    }

    public void setGateCode(String gateCode) {
        requireStatus(FlightStatus.SCHEDULED, FlightStatus.DELAYED);
        this.gateCode = gateCode;
    }

    public ZonedDateTime localActualArrival() {
        if (actualArrival == null) return null;
        return actualArrival.atZone(destination.getTimeZoneId());
    }

    public void addCabinCrew(int employeeId) {
        requireStatus(FlightStatus.SCHEDULED, FlightStatus.DELAYED);
        if (!cabinCrewIds.contains(employeeId)) cabinCrewIds.add(employeeId);
    }

    public void removeCabinCrew(Integer employeeId) {
        requireStatus(FlightStatus.SCHEDULED, FlightStatus.DELAYED);
        cabinCrewIds.remove(employeeId);
    }

    public List<Integer> getCabinCrewIds() {
        return Collections.unmodifiableList(cabinCrewIds);
    }

    public void reassignAircraft(int newAircraftId) {
        requireStatus(FlightStatus.SCHEDULED, FlightStatus.DELAYED);
        this.aircraftId = newAircraftId;
    }

    // Mimicking ORM setting the generated entity ID
    public void setID(int id) {
        if (this.id != 0) return;
        this.id = id;
    }

    private void requireStatus(FlightStatus... allowed) {
        for (FlightStatus s : allowed) if (this.status == s) return;
        throw new IllegalStateException(
                "Operation not allowed in status " + status + ". Allowed: " + Arrays.toString(allowed));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Flight)) return false;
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