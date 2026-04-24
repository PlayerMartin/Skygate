package cz.muni.fi.pa165.employeeservice.application.dto;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Reason;

import java.time.LocalDateTime;

/**
 *
 * @author Vladimir Borek
 */
public record TimeSlotReservationDto(
        LocalDateTime from,
        LocalDateTime to,
        Reason reason
) {
}