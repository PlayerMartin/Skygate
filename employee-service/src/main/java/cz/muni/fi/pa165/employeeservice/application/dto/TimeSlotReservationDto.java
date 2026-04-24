package cz.muni.fi.pa165.employeeservice.application.dto;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Reason;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 *
 * @author Vladimir Borek
 */
@Schema(name = "TimeSlotReservationDto", description = "Reservation interval returned by the API")
public record TimeSlotReservationDto(
        @Schema(example = "2026-06-03T08:00:00") LocalDateTime from,
        @Schema(example = "2026-06-03T12:00:00") LocalDateTime to,
        @Schema(example = "WORK") Reason reason
) {
}