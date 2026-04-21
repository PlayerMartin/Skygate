package cz.muni.fi.pa165.employeeservice.presentation.requests;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotEmpty;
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
        @NotEmpty Set<Qualification> captainQualifications,
        @NotEmpty Set<Qualification> flightAttendantQualifications,
        @NotEmpty Set<Language> crewLanguages
) {
    @AssertTrue(message = "'from' must be before 'to'")
    public boolean isValidInterval() {
        return from != null && to != null && from.isBefore(to);
    }
}
