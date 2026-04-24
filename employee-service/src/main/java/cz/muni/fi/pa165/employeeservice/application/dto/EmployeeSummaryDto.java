package cz.muni.fi.pa165.employeeservice.application.dto;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.shared.enums.employee.Role;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 *
 * @author Vladimir Borek
 */
@Schema(name = "EmployeeSummaryDto", description = "Short employee representation used in lists")
public record EmployeeSummaryDto(
        @Schema(example = "1") Integer id,
        @Schema(example = "John") String firstName,
        @Schema(example = "Doe") String lastName,
        @Schema(example = "PILOT") Role role,
        @Schema(example = "ACTIVE") Status status
) {
}
