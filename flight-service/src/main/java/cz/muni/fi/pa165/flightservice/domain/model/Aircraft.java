package cz.muni.fi.pa165.flightservice.domain.model;


import lombok.Getter;

import java.util.Objects;

@Getter
public class Aircraft {
    private final int id;
    private final String registrationNumber;
    private final String model;
    private final int totalSeats;

    public Aircraft(int id, String registrationNumber, String model, int totalSeats) {
        Objects.requireNonNull(registrationNumber, "Registration number is required");
        Objects.requireNonNull(model, "Model is required");
        if (totalSeats <= 0) throw new IllegalArgumentException("Total seats must be positive");
        this.id = id;
        this.registrationNumber = registrationNumber;
        this.model = model;
        this.totalSeats = totalSeats;
    }

    public void recordFlight(String flightId) {
        Objects.requireNonNull(flightId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Aircraft)) return false;
        return registrationNumber.equals(((Aircraft) o).registrationNumber);
    }

    @Override
    public int hashCode() {
        return registrationNumber.hashCode();
    }

    @Override
    public String toString() {
        return "Aircraft[" + registrationNumber + " " + model + "]";
    }
}