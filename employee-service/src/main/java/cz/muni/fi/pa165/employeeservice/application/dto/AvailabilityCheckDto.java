package cz.muni.fi.pa165.employeeservice.application.dto;

/**
 *
 * @author Vladimir Borek
 */
public record AvailabilityCheckDto(
        boolean available,
        String violationReason
) {
}