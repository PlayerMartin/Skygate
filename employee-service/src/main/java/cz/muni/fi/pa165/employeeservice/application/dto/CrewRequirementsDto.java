package cz.muni.fi.pa165.employeeservice.application.dto;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;

import java.time.LocalDateTime;
import java.util.Set;

/**
 *
 * @author Vladimir Borek
 */

public record CrewRequirementsDto(
        LocalDateTime from,
        LocalDateTime to,
        Set<Qualification> captainQualifications,
        Set<Qualification> copilotQualifications,
        Set<Qualification> flightAttendantQualifications,
        Set<Language> crewLanguages
) {
}
