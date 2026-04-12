package cz.muni.fi.pa165.airportservice.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.ZoneId;
import java.util.Objects;

@Getter
@Setter
public class Airport {
    private Integer id;
    private String country;
    private String city;
    private String airportCode;
    private ZoneId timeZone;
    private int xCoordinate;
    private int yCoordinate;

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
        this.airportCode = requireText(airportCode, "airportCode").toUpperCase();
        this.timeZone = Objects.requireNonNull(timeZone, "timeZone must not be null");
        this.xCoordinate = xCoordinate;
        this.yCoordinate = yCoordinate;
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
