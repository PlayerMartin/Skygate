package cz.muni.fi.pa165.employeeservice.application.dto;

import java.time.LocalDateTime;

/**
 *
 * @author Vladimir Borek
 */
public record TimeSlotDto(
        LocalDateTime from,
        LocalDateTime to
) {
}