package cz.muni.fi.pa165.airportservice.application.exception;

public class UnknownTimeZoneException extends RuntimeException {
    public UnknownTimeZoneException(String timeZoneId) {
        super("Unknown time zone id: " + timeZoneId);
    }
}
