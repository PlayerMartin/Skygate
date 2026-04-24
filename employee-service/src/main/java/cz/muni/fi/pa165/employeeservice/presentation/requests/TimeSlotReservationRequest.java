package cz.muni.fi.pa165.employeeservice.presentation.requests;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Reason;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 *
 * @author Vladimir Borek
 */
public record TimeSlotReservationRequest(
        @Schema(description = "Reservation start timestamp", example = "2026-06-03T08:00:00")
        @NotNull LocalDateTime from,

        @Schema(description = "Reservation end timestamp", example = "2026-06-03T12:00:00")
        @NotNull LocalDateTime to,

        @Schema(description = "Reason for the reservation", example = "WORK")
        @NotNull Reason reason
) {

    @AssertTrue(message = "'from' must be before 'to'")
    public boolean isValidInterval() {
        return from != null && to != null && from.isBefore(to);
    }
}
