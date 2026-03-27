package cz.muni.fi.pa165.airportservice.domain.model;

import java.time.ZoneId;
import java.util.Objects;

public class Airport {
    private final Integer id;
    private final String country;
    private final String city;
    private final String airportCode;
    private final ZoneId timeZone;
    private final int xCoordinate;
    private final int yCoordinate;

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

    public Integer getId() {
        return id;
    }

    public String getCountry() {
        return country;
    }

    public String getCity() {
        return city;
    }

    public String getAirportCode() {
        return airportCode;
    }

    public ZoneId getTimeZone() {
        return timeZone;
    }

    public int getXCoordinate() {
        return xCoordinate;
    }

    public int getYCoordinate() {
        return yCoordinate;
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
