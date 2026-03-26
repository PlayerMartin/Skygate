package cz.muni.fi.pa165.employeeservice.domain.model;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 *
 * @author Vladimir Borek
 */
public record TimeSlot(LocalDateTime from, LocalDateTime to, Status status) {
	public TimeSlot {
		Objects.requireNonNull(from, "from must not be null");
		Objects.requireNonNull(to, "to must not be null");
		Objects.requireNonNull(status, "status must not be null");

		if (!from.isBefore(to)) {
			throw new IllegalArgumentException("from must be before to");
		}
	}

	public boolean overlaps(LocalDateTime otherFrom, LocalDateTime otherTo) {
		Objects.requireNonNull(otherFrom, "otherFrom must not be null");
		Objects.requireNonNull(otherTo, "otherTo must not be null");

		return from.isBefore(otherTo) && otherFrom.isBefore(to);
	}
}
