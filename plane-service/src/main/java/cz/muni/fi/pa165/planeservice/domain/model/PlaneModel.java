package cz.muni.fi.pa165.planeservice.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "plane_models")
public class PlaneModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String manufacturer;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int capacity;

    @Column(name = "range_km", nullable = false)
    private int rangeKm;

    @Column(name = "speed_kmh", nullable = false)
    private int speedKmh;

    protected PlaneModel() {
    }

    public PlaneModel(
            Integer id,
            String manufacturer,
            String name,
            int capacity,
            int rangeKm,
            int speedKmh
    ) {
        this.id = requirePositiveIfPresent(id, "id");
        this.manufacturer = requireText(manufacturer, "manufacturer");
        this.name = requireText(name, "name");
        this.capacity = requirePositive(capacity, "capacity");
        this.rangeKm = requirePositive(rangeKm, "rangeKm");
        this.speedKmh = requirePositive(speedKmh, "speedKmh");
    }

    public Integer getId() {
        return id;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public String getName() {
        return name;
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

    public PlaneModel withId(int id) {
        return new PlaneModel(id, manufacturer, name, capacity, rangeKm, speedKmh);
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
