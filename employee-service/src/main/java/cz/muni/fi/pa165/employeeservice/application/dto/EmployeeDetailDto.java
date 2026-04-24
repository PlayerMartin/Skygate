package cz.muni.fi.pa165.employeeservice.application.dto;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.shared.enums.employee.Role;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.Set;

/**
 *
 * @author Vladimir Borek
 */
@Schema(name = "EmployeeDetailDto", description = "Detailed employee representation")
public record EmployeeDetailDto(
        @Schema(example = "1") Integer id,
        @Schema(example = "John") String firstName,
        @Schema(example = "Doe") String lastName,
        @Schema(example = "PILOT") Role role,
        @Schema(example = "ACTIVE") Status status,
        @Schema(description = "Qualifications of the employee") Set<Qualification> qualifications,
        @Schema(description = "Languages spoken by the employee") Set<Language> languages,
        @Schema(description = "Existing employee reservations") List<TimeSlotReservationDto> timeSlotReservationDtos
) {
}
