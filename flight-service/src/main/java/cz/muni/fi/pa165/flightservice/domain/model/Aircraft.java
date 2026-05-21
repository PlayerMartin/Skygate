package cz.muni.fi.pa165.flightservice.domain.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
    @Column(nullable = false, unique = true)
    private int foreignId;

    @Column(name = "capacity", nullable = false)
    private int capacity;

    @Column(name = "rangeKm", nullable = false)
    private int rangeKm;

    @Column(nullable = false)
    private int speed;

    public Aircraft(int foreignId, int capacity, int rangeKm, int speed) {
        if (capacity <= 0)
            throw new IllegalArgumentException("Total seats must be positive");
        if (speed <= 0)
            throw new IllegalArgumentException("Speed must be positive");
        this.foreignId = foreignId;
        this.capacity = capacity;
        this.rangeKm = rangeKm;
        this.speed = speed;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Aircraft))
            return false;
        return foreignId == ((Aircraft) o).foreignId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(foreignId);
    }

    @Override
    public String toString() {
        return "Aircraft[" + foreignId + "]";
    }
}
