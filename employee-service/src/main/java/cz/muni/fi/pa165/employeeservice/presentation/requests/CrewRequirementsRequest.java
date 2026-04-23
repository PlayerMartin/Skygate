package cz.muni.fi.pa165.employeeservice.presentation.requests;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

/**
 *
 * @author Vladimir Borek
 */
public record CrewRequirementsRequest(
        TimeSlotReservationRequest timeSlotReservationRequest,
        @NotEmpty Set<Qualification> pilotQualifications,
        @NotEmpty Set<Qualification> flightAttendantQualifications,
        @NotEmpty Set<Language> crewLanguages
) {
}
