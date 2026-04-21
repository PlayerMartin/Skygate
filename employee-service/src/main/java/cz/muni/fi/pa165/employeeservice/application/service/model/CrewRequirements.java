package cz.muni.fi.pa165.employeeservice.application.service.model;

import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlotReservation;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;

import java.util.Set;

/**
 *
 * @author Vladimir Borek
 */
public record CrewRequirements(
        TimeSlotReservation timeSlotReservation,
        Set<Qualification> pilotQualifications,
        Set<Qualification> flightAttendantQualifications,
        Set<Language> crewLanguages) {
}
