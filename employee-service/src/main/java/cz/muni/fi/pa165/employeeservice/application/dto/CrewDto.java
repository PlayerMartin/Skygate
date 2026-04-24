package cz.muni.fi.pa165.employeeservice.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 *
 * @author Vladimir Borek
 */
@Schema(name = "CrewDto", description = "Eligible crew members separated by role")
public record CrewDto(
        @Schema(description = "Eligible pilots") List<EmployeeSummaryDto> pilots,
        @Schema(description = "Eligible flight attendants") List<EmployeeSummaryDto> flightAttendants
) {
}
