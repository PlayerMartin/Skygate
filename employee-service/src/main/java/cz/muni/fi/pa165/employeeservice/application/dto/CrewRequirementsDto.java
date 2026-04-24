package cz.muni.fi.pa165.employeeservice.application.dto;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

/**
 *
 * @author Vladimir Borek
 */

@Schema(name = "CrewRequirementsDto", description = "Crew eligibility requirements representation")
public record CrewRequirementsDto(
        @Schema(description = "Reservation interval being planned") TimeSlotReservationDto timeSlotReservationDto,
        @Schema(description = "Required pilot qualifications") Set<Qualification> pilotQualifications,
        @Schema(description = "Required flight attendant qualifications") Set<Qualification> flightAttendantQualifications,
        @Schema(description = "Required crew languages") Set<Language> crewLanguages
) {
}