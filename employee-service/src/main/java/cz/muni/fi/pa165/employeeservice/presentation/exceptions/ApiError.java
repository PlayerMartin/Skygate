package cz.muni.fi.pa165.employeeservice.presentation.exceptions;

/**
 *
 * @author Vladimir Borek
 */
public record ApiError(
        int status,
        String message
) {
}
