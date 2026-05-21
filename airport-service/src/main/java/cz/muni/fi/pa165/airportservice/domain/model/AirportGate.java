package cz.muni.fi.pa165.airportservice.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;

import java.util.Objects;

@Getter
@Entity
@Table(
        name = "airport_gates",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_airport_gates_airport_gate_code", columnNames = {"airport_id", "gate_code"})
        }
)
public class AirportGate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "gate_code", nullable = false)
    private String gateCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "airport_id", nullable = false)
    private Airport airport;

    protected AirportGate() {
    }

    public AirportGate(Integer id, String gateCode) {
        this.id = requirePositiveIfPresent(id, "id");
        this.gateCode = normalizeGateCode(gateCode);
    }

    void setAirport(Airport airport) {
        this.airport = airport;
    }

    public void setGateCode(String gateCode) {
        this.gateCode = normalizeGateCode(gateCode);
    }

    private static String normalizeGateCode(String gateCode) {
        if (gateCode == null || gateCode.isBlank()) {
            throw new IllegalArgumentException("gateCode must not be blank");
        }

        return gateCode.toUpperCase();
    }

    private static Integer requirePositiveIfPresent(Integer value, String fieldName) {
        if (value == null) {
            return null;
        }

        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }

        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof AirportGate gate)) return false;
        return Objects.equals(gateCode, gate.gateCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(gateCode);
    }
}
