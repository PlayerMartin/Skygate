package cz.muni.fi.pa165.employeeservice.application.dto;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Role;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;

/**
 *
 * @author Vladimir Borek
 */
public record EmployeeSummaryDto(
        Integer id,
        String firstName,
        String lastName,
        Role role,
        Status status
) {
}
