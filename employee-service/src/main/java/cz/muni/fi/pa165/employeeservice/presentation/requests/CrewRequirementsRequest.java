package cz.muni.fi.pa165.employeeservice.presentation.requests;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

/**
 *
 * @author Vladimir Borek
 */
public record CrewRequirementsRequest(
        @Schema(description = "Requested reservation interval for the crew")
        @Valid @NotNull TimeSlotReservationRequest timeSlotReservationRequest,

        @Schema(description = "Qualifications every pilot must satisfy", example = "[\"SAFETY_TRAINING\"]")
        @NotEmpty Set<Qualification> pilotQualifications,

        @Schema(description = "Qualifications every flight attendant must satisfy", example = "[\"SAFETY_TRAINING\"]")
        @NotEmpty Set<Qualification> flightAttendantQualifications,

        @Schema(description = "Languages required for the crew", example = "[\"ENGLISH\"]")
        @NotEmpty Set<Language> crewLanguages
) {
}
