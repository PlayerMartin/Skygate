package cz.muni.fi.pa165.employeeservice.presentation.requests;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 *
 * @author Vladimir Borek
 */
public record TimeSlotRequest(
        @NotNull LocalDateTime from,
        @NotNull LocalDateTime to
) {
}
