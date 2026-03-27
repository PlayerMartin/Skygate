package cz.muni.fi.pa165.flightservice.domain.model;

import lombok.Getter;

import java.time.ZoneId;
import java.util.Objects;

@Getter
public class Airport {
    private final int id;
    private final String code;
    private final String name;
    private final String city;
    private final String country;
    private final ZoneId timeZoneId;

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