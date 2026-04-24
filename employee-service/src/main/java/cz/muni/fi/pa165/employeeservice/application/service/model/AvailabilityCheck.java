package cz.muni.fi.pa165.employeeservice.application.service.model;

/**
 *
 * @author Vladimir Borek
 */
public record AvailabilityCheck(
        boolean available,
        String violationReason
) {
}