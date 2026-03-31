package cz.muni.fi.pa165.employeeservice.application.dto;

import java.util.List;

/**
 *
 * @author Vladimir Borek
 */
public record CrewDto(
        List<EmployeeSummaryDto> pilots,
        List<EmployeeSummaryDto> flightAttendants
) {
}
