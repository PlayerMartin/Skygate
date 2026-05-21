package cz.muni.fi.pa165.airportservice.application.exception;

public class AirportGateNotFoundException extends RuntimeException {
    public AirportGateNotFoundException(String message) {
        super(message);
    }
}
