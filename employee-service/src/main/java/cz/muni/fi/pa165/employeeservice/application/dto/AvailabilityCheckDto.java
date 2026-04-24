package cz.muni.fi.pa165.employeeservice.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 *
 * @author Vladimir Borek
 */
@Schema(name = "AvailabilityCheckDto", description = "Result of an employee availability check")
public record AvailabilityCheckDto(
        @Schema(description = "Whether the employee is available for the requested interval", example = "true")
        boolean available,

        @Schema(description = "Reason why the employee is not available, null when available", example = "Employee is terminated")
        String violationReason
) {
}