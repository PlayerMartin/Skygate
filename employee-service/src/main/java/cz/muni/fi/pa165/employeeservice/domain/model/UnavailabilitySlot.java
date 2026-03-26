package cz.muni.fi.pa165.employeeservice.domain.model;

import java.time.LocalDateTime;

/**
 *
 * @author Vladimir Borek
 */
public record UnavailabilitySlot(LocalDateTime from, LocalDateTime to) {
}
