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
@Table(name = "gate", uniqueConstraints = {
        @UniqueConstraint(name = "uk_gate_airport_code", columnNames = {"airport_id", "code"})
})
public class Gate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(lombok.AccessLevel.NONE)
    private int id;

    @Setter(lombok.AccessLevel.NONE)
    @Column(nullable = false, unique = true)
    private int foreignId;

    @Column(nullable = false)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "airport_id", nullable = false)
    private Airport airport;

    public Gate(int foreignId, String code, Airport airport) {
        Objects.requireNonNull(code, "Gate code is required");
        Objects.requireNonNull(airport, "Airport is required");
        this.foreignId = foreignId;
        this.code = code;
        this.airport = airport;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Gate)) return false;
        return foreignId == ((Gate) o).foreignId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(foreignId);
    }

    @Override
    public String toString() {
        return "Gate[" + code + " @ " + (airport != null ? airport.getForeignId() : "?") + "]";
    }
}
