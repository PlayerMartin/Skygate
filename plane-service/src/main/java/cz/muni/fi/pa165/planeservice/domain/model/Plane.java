package cz.muni.fi.pa165.planeservice.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "planes")
public class Plane {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "registration_code", nullable = false)
    private String registrationCode;

    @ManyToOne(optional = false)
    @JoinColumn(name = "model_id")
    private PlaneModel model;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlaneStatus status;

    @Column(name = "maintenance_until")
    private Instant maintenanceUntil;

    protected Plane() {
    }

    public Plane(
            Integer id,
            String registrationCode,
            PlaneModel model,
            PlaneStatus status,
            Instant maintenanceUntil
    ) {
        this.id = requirePositiveIfPresent(id, "id");
        this.registrationCode = requireText(registrationCode, "registrationCode");
        this.model = Objects.requireNonNull(model, "model must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.maintenanceUntil = maintenanceUntil;
    }

    public Integer getId() {
        return id;
    }

    public String getRegistrationCode() {
        return registrationCode;
    }

    public PlaneModel getModel() {
        return model;
    }

    public PlaneStatus getStatus() {
        return status;
    }

    public Instant getMaintenanceUntil() {
        return maintenanceUntil;
    }

    public Plane withId(int id) {
        return new Plane(id, registrationCode, model, status, maintenanceUntil);
    }

    public Plane withStatus(PlaneStatus status, Instant maintenanceUntil) {
        return new Plane(id, registrationCode, model, status, maintenanceUntil);
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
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
}
