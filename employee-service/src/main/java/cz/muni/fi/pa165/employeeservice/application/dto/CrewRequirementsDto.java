package cz.muni.fi.pa165.employeeservice.application.dto;

import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlot;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;

import java.util.Set;

/**
 *
 * @author Vladimir Borek
 */

public record CrewRequirementsDto(
        TimeSlot timeSlot,
        Set<Qualification> pilotQualifications,
        Set<Qualification> flightAttendantQualifications,
        Set<Language> crewLanguages
) {
}
