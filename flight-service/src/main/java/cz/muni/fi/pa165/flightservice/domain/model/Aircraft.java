package cz.muni.fi.pa165.flightservice.domain.model;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Entity
@Getter
@Setter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@Table(name = "aircraft")
public class Aircraft {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(lombok.AccessLevel.NONE)
    private int id;

    @Column(name = "registration_number", nullable = false)
    private String registrationNumber;

    @Column(nullable = false)
    private String model;

    @Column(name = "total_seats", nullable = false)
    private int totalSeats;

    public Aircraft(int id, String registrationNumber, String model, int totalSeats) {
        Objects.requireNonNull(registrationNumber, "Registration number is required");
        Objects.requireNonNull(model, "Model is required");
        if (totalSeats <= 0) throw new IllegalArgumentException("Total seats must be positive");
        this.id = id;
        this.registrationNumber = registrationNumber;
        this.model = model;
        this.totalSeats = totalSeats;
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