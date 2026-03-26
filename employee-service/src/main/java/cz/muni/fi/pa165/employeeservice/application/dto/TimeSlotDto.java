package cz.muni.fi.pa165.employeeservice.application.dto;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;

import java.time.LocalDateTime;

/**
 *
 * @author Vladimir Borek
 */
public record TimeSlotDto(
        LocalDateTime from,
        LocalDateTime to,
        Status status
) {
}