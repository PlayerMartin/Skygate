package cz.muni.fi.pa165.flightservice.application.exception;

public class FlightReservationConflictException extends RuntimeException {
    public FlightReservationConflictException(String message) {
        super(message);
    }
}
