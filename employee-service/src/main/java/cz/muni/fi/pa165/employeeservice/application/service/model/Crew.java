package cz.muni.fi.pa165.employeeservice.application.service.model;

import cz.muni.fi.pa165.employeeservice.domain.model.Employee;

import java.util.List;

/**
 *
 * @author Vladimir Borek
 */

public record Crew(
        List<Employee> pilots,
        List<Employee> flightAttendants
) {
}
