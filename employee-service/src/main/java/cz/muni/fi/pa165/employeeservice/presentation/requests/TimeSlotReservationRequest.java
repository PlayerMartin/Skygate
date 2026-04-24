package cz.muni.fi.pa165.employeeservice.presentation.requests;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Reason;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 *
 * @author Vladimir Borek
 */
public record TimeSlotReservationRequest(
        @NotNull LocalDateTime from,
        @NotNull LocalDateTime to,
        @NotNull Reason reason
        ) {

        @AssertTrue(message = "'from' must be before 'to'")
        public boolean isValidInterval() {
                return from != null && to != null && from.isBefore(to);
        }
}
