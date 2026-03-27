package cz.muni.fi.pa165.flightservice.domain.utils;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SearchFilter {
    private Integer aircraftID;
    private Integer originAirportID;
    private Integer destinationAirportID;
    private Instant departureTime;
    private Instant arrivalTime;

    @Override
    public String toString() {
        return "SearchFilter [aircraftID=" + aircraftID + ", originAirportID="
                + originAirportID + ", destinationAirportID=" + destinationAirportID
                + ", departureTime=" + departureTime + ", arrivalTime="
                + arrivalTime + "]";
    }
}
