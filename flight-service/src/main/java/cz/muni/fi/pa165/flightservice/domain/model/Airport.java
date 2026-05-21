package cz.muni.fi.pa165.flightservice.domain.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Getter
@Setter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@Table(name = "airport")
public class Airport {
    @OneToMany(mappedBy = "airport", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<Gate> gates = new ArrayList<>();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(lombok.AccessLevel.NONE)
    private int id;

    @Setter(lombok.AccessLevel.NONE)
    @Column(nullable = false, unique = true)
    private int foreignId;

    @Column(name = "x_coord", nullable = false)
    private int xCoord;

    @Column(name = "y_coord", nullable = false)
    private int yCoord;

    public Airport(int id, int foreignId, int xCoord, int yCoord) {
        this.id = id;
        this.foreignId = foreignId;
        this.xCoord = xCoord;
        this.yCoord = yCoord;
    }

    public double distanceTo(Airport other) {
        int dx = this.xCoord - other.xCoord;
        int dy = this.yCoord - other.yCoord;
        return Math.sqrt(dx * (double) dx + dy * (double) dy);
    }

    public void addGate(Gate gate) {
        Objects.requireNonNull(gate, "Gate must not be null");
        gates.add(gate);
        gate.setAirport(this);
    }

    public void removeGate(Gate gate) {
        gates.remove(gate);
        gate.setAirport(null);
    }

    public List<Gate> getGates() {
        return Collections.unmodifiableList(gates);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Airport)) return false;
        return foreignId == ((Airport) o).foreignId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(foreignId);
    }

    @Override
    public String toString() {
        return "Airport[" + foreignId + "]";
    }
}
