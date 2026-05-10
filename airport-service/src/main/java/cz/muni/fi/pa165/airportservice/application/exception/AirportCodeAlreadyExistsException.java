package cz.muni.fi.pa165.airportservice.application.exception;

public class AirportCodeAlreadyExistsException extends RuntimeException {
    public AirportCodeAlreadyExistsException(String airportCode) {
        super("Airport with code " + airportCode + " already exists");
    }
}
