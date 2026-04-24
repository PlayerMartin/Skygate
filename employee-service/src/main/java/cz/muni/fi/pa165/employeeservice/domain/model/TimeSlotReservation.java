package cz.muni.fi.pa165.employeeservice.domain.model;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Reason;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 *
 * @author Vladimir Borek
 */
public record TimeSlotReservation(LocalDateTime from, LocalDateTime to, Reason reason) {
    public TimeSlotReservation {
        Objects.requireNonNull(from, "from must not be null");
        Objects.requireNonNull(to, "to must not be null");
        Objects.requireNonNull(reason, "reason must not be null");


        if (!from.isBefore(to)) {
            throw new IllegalArgumentException("from must be before to");
        }
    }

    public boolean overlaps(TimeSlotReservation other) {
        Objects.requireNonNull(other, "other must not be null");
        return from.isBefore(other.to()) && other.from().isBefore(to);
    }
}
