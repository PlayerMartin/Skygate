package cz.muni.fi.pa165.employeeservice.application.exceptions;

/**
 *
 * @author Vladimir Borek
 */

public class ReservationException extends RuntimeException {
    public ReservationException(String message) {
        super(message);
    }
}
