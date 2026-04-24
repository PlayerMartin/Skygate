package cz.muni.fi.pa165.employeeservice.presentation.requests;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.shared.enums.employee.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

/**
 *
 * @author Vladimir Borek
 */
public record EmployeeRequest(
        @Schema(description = "First name of the employee", example = "John")
        @NotBlank String firstName,

        @Schema(description = "Last name of the employee", example = "Doe")
        @NotBlank String lastName,

        @Schema(description = "Role assigned to the employee", example = "PILOT")
        @NotNull Role role,

        @Schema(description = "Current employment status", example = "ACTIVE")
        @NotNull Status status,

        @Schema(description = "Qualifications assigned to the employee", example = "[\"SAFETY_TRAINING\", \"CPR_CERTIFICATION\"]")
        @NotEmpty Set<Qualification> qualifications,

        @Schema(description = "Languages spoken by the employee", example = "[\"ENGLISH\", \"GERMAN\"]")
        @NotEmpty Set<Language> languages
) {
}
