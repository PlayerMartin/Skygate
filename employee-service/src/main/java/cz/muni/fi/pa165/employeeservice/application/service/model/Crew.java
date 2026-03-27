package cz.muni.fi.pa165.employeeservice.application.service.model;

import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;

import java.util.List;
import java.util.Set;

/**
 *
 * @author Vladimir Borek
 */

public record Crew(
        List<Employee> captains,
        List<Employee> copilots,
        List<Employee> flightAttendants,
        Set<Qualification> captainQualifications,
        Set<Qualification> copilotQualifications,
        Set<Qualification> flightAttendantQualifications,
        Set<Language> crewLanguages

) {
}
