package cz.muni.fi.pa165.flightservice.domain.utils;

import lombok.Getter;

import java.time.Instant;

@Getter
public class SearchFilter {
	private final int aircraftID;
	private final int originAirportID;
	private final int destinationAirportID;
	private final Instant departureTime;
	private final Instant arrivalTime;

	public SearchFilter(int aircraftID, int originAirportID, int destinationAirportID, Instant departureTime, Instant arrivalTime) {
		this.aircraftID = aircraftID;
		this.originAirportID = originAirportID;
		this.destinationAirportID = destinationAirportID;
		this.departureTime = departureTime;
		this.arrivalTime = arrivalTime;
	}
}
