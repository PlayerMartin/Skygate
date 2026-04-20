package cz.muni.fi.pa165.flightservice.domain.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.ZoneId;
import java.util.Objects;

@Entity
@Getter
@Setter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@Table(name = "airport")
public class Airport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(lombok.AccessLevel.NONE)
    private int id;

    @Column(nullable = false)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String country;

    @Column(nullable = false)
    private ZoneId timeZoneId;

    public Airport(int id) {
        this.id = id;
        code = null;
        name = null;
        city = null;
        country = null;
        timeZoneId = null;
    }

    public Airport(int id, String code, String name, String city, String country, ZoneId timeZoneId) {
        Objects.requireNonNull(code, "Airport code required");
        Objects.requireNonNull(timeZoneId, "Time zone is required");
        this.id = id;
        this.code = code.toUpperCase();
        this.name = name;
        this.city = city;
        this.country = country;
        this.timeZoneId = timeZoneId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Airport)) return false;
        return code.equals(((Airport) o).code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return "Airport[" + code + "]";
    }
}