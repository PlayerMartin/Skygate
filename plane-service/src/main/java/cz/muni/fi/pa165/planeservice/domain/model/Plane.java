package cz.muni.fi.pa165.planeservice.domain.model;

import java.time.Instant;
import java.util.Objects;

public class Plane {
    private final Integer id;
    private final String name;
    private final String manufacturer;
    private final String model;
    private final int capacity;
    private final int rangeKm;
    private final int speedKmh;
    private final PlaneStatus status;
    private final Instant maintenanceUntil;

    public Plane(
            Integer id,
            String name,
            String manufacturer,
            String model,
            int capacity,
            int rangeKm,
            int speedKmh,
            PlaneStatus status,
            Instant maintenanceUntil
    ) {
        this.id = requirePositiveIfPresent(id, "id");
        this.name = requireText(name, "name");
        this.manufacturer = requireText(manufacturer, "manufacturer");
        this.model = requireText(model, "model");
        this.capacity = requirePositive(capacity, "capacity");
        this.rangeKm = requirePositive(rangeKm, "rangeKm");
        this.speedKmh = requirePositive(speedKmh, "speedKmh");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.maintenanceUntil = maintenanceUntil;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public String getModel() {
        return model;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getRangeKm() {
        return rangeKm;
    }

    public int getSpeedKmh() {
        return speedKmh;
    }

    public PlaneStatus getStatus() {
        return status;
    }

    public Instant getMaintenanceUntil() {
        return maintenanceUntil;
    }

    public Plane withId(int id) {
        return new Plane(id, name, manufacturer, model, capacity, rangeKm, speedKmh, status, maintenanceUntil);
    }

    public Plane withStatus(PlaneStatus status, Instant maintenanceUntil) {
        return new Plane(id, name, manufacturer, model, capacity, rangeKm, speedKmh, status, maintenanceUntil);
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    private static int requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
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
