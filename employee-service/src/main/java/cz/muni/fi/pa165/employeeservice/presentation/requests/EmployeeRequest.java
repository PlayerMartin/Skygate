package cz.muni.fi.pa165.employeeservice.presentation.requests;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Role;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

/**
 *
 * @author Vladimir Borek
 */
public record EmployeeRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotNull Role role,
        @NotNull Status status,
        @NotEmpty Set<Qualification> qualifications,
        @NotEmpty Set<Language> languages
) {
}
