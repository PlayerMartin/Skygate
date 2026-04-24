package cz.muni.fi.pa165.employeeservice.application.dto;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.shared.enums.employee.Role;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

/**
 *
 * @author Vladimir Borek
 */
@Schema(name = "EmployeeUserInputDto", description = "Internal DTO carrying employee input data for create and update operations")
public record EmployeeUserInputDto(
        @Schema(description = "First name of the employee", example = "John")
        String firstName,

        @Schema(description = "Last name of the employee", example = "Doe")
        String lastName,

        @Schema(description = "Role assigned to the employee", example = "PILOT")
        Role role,

        @Schema(description = "Current employment status", example = "ACTIVE")
        Status status,

        @Schema(description = "Qualifications assigned to the employee", example = "[\"SAFETY_TRAINING\", \"CPR_CERTIFICATION\"]")
        Set<Qualification> qualifications,

        @Schema(description = "Languages spoken by the employee", example = "[\"ENGLISH\", \"GERMAN\"]")
        Set<Language> languages
) {
}