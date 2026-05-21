package cz.muni.fi.pa165.airportservice.domain.model;

import cz.muni.fi.pa165.airportservice.infrastructure.persistence.ZoneIdAttributeConverter;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Getter
@Setter
@Entity
@Table(
        name = "airports",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_airports_airport_code", columnNames = "airport_code")
        }
)
public class Airport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String country;

    @Column(nullable = false)
    private String city;

    @Column(name = "airport_code", nullable = false, length = 3)
    private String airportCode;

    @Convert(converter = ZoneIdAttributeConverter.class)
    @Column(name = "time_zone", nullable = false)
    private ZoneId timeZone;

    @Column(name = "x_coordinate", nullable = false)
    private int xCoordinate;

    @Column(name = "y_coordinate", nullable = false)
    private int yCoordinate;

    @Column(name = "waiting_passenger_count", nullable = false)
    private int waitingPassengerCount;

    @OneToMany(mappedBy = "airport", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AirportGate> gates = new ArrayList<>();

    protected Airport() {
    }

    public Airport(
            Integer id,
            String country,
            String city,
            String airportCode,
            ZoneId timeZone,
            int xCoordinate,
            int yCoordinate
    ) {
        this.id = requirePositiveIfPresent(id, "id");
        this.country = requireText(country, "country");
        this.city = requireText(city, "city");
        this.airportCode = normalizeAirportCode(airportCode);
        this.timeZone = Objects.requireNonNull(timeZone, "timeZone must not be null");
        this.xCoordinate = xCoordinate;
        this.yCoordinate = yCoordinate;
        this.waitingPassengerCount = 0;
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

    public void setAirportCode(String airportCode) {
        this.airportCode = normalizeAirportCode(airportCode);
    }

    private static String normalizeAirportCode(String airportCode) {
        return requireText(airportCode, "airportCode").toUpperCase();
    }

    public AirportGate addGate(String gateCode) {
        AirportGate gate = new AirportGate(null, gateCode);
        if (gates.stream().anyMatch(existingGate -> existingGate.getGateCode().equals(gate.getGateCode()))) {
            throw new IllegalArgumentException("Gate with code " + gate.getGateCode() + " already exists at airport " + airportCode);
        }

        gate.setAirport(this);
        gates.add(gate);
        return gate;
    }

    public Optional<AirportGate> removeGate(Integer gateId) {
        Optional<AirportGate> gate = gates.stream()
                .filter(existingGate -> Objects.equals(existingGate.getId(), gateId))
                .findFirst();

        gate.ifPresent(existingGate -> {
            gates.remove(existingGate);
            existingGate.setAirport(null);
        });

        return gate;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Airport airport)) return false;
        return xCoordinate == airport.xCoordinate &&
                yCoordinate == airport.yCoordinate &&
                Objects.equals(country, airport.country) &&
                Objects.equals(city, airport.city) &&
                Objects.equals(airportCode, airport.airportCode) &&
                Objects.equals(timeZone, airport.timeZone);
    }

    @Override
    public int hashCode() {
        return Objects.hash(country, city, airportCode, timeZone, xCoordinate, yCoordinate);
    }
}
