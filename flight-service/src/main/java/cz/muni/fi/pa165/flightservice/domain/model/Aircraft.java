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

    @Setter(lombok.AccessLevel.NONE)
    @Column(nullable = false)
    private int foreignId;

    @Column(name = "registration_number", nullable = false)
    private String registrationNumber;

    @Column(nullable = false)
    private String modelName;

    @Column(name = "capacity", nullable = false)
    private int capacity;

    @Column(name = "speed", nullable = false)
    private int speed;

    @Column(name = "range", nullable = false)
    private int range;

    public Aircraft(int foreignId, String registrationNumber, String modelName, int capacity, int speed, int range) {
        Objects.requireNonNull(registrationNumber, "Registration number is required");
        Objects.requireNonNull(modelName, "Model is required");
        if (capacity <= 0) throw new IllegalArgumentException("Total seats must be positive");
        this.foreignId = foreignId;
        this.registrationNumber = registrationNumber;
        this.modelName = modelName;
        this.capacity = capacity;
        this.speed = speed;
        this.range = range;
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
        return "Aircraft[" + registrationNumber + " " + modelName + "]";
    }
}