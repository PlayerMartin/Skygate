package cz.muni.fi.pa165.employeeservice.application.dto;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;

import java.util.List;
import java.util.Set;

/**
 *
 * @author Vladimir Borek
 */
public record CrewDto(
        List<EmployeeSummaryDto> captains,
        List<EmployeeSummaryDto> copilots,
        List<EmployeeSummaryDto> flightAttendants,
        Set<Qualification> captainQualifications,
        Set<Qualification> copilotQualifications,
        Set<Qualification> flightAttendantQualifications,
        Set<Language> crewLanguages
) {
}
