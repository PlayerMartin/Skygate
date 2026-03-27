package cz.muni.fi.pa165.employeeservice.presentation.requests;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.Set;

/**
 *
 * @author Vladimir Borek
 */
public record CrewRequirementsRequest(
        @NotNull LocalDateTime from,
        @NotNull LocalDateTime to,
        @NotNull Set<Qualification> captainQualifications,
        @NotNull Set<Qualification> copilotQualifications,
        @NotNull Set<Qualification> flightAttendantQualifications,
        @NotNull Set<Language> crewLanguages
) {
}
