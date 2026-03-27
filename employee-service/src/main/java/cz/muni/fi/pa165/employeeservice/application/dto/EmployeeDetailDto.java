package cz.muni.fi.pa165.employeeservice.application.dto;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Role;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;

import java.util.List;
import java.util.Set;

/**
 *
 * @author Vladimir Borek
 */
public record EmployeeDetailDto(
        Integer id,
        String firstName,
        String lastName,
        Role role,
        Status status,
        Set<Qualification> qualifications,
        Set<Language> languages,
        List<TimeSlotDto> unavailabilitySlots
) {
}
