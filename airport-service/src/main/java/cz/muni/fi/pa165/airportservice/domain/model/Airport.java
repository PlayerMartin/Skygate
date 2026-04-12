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
    private int waitingPassengerCount;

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
