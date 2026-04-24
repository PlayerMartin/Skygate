package cz.muni.fi.pa165.employeeservice.domain.model;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Reason;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.time.LocalDateTime;
import java.util.Objects;

@Embeddable
public class TimeSlotReservation {

    @Column(name = "starts_at", nullable = false)
    private LocalDateTime from;

    @Column(name = "ends_at", nullable = false)
    private LocalDateTime to;

    @Enumerated(EnumType.STRING)
    @Column(name = "reason", nullable = false, length = 32)
    private Reason reason;

    protected TimeSlotReservation() {
    }

    public TimeSlotReservation(LocalDateTime from, LocalDateTime to, Reason reason) {
        this.from = Objects.requireNonNull(from, "from must not be null");
        this.to = Objects.requireNonNull(to, "to must not be null");
        this.reason = Objects.requireNonNull(reason, "reason must not be null");

        if (!from.isBefore(to)) {
            throw new IllegalArgumentException("from must be before to");
        }
    }

    public LocalDateTime from() {
        return from;
    }

    public LocalDateTime to() {
        return to;
    }

    public Reason reason() {
        return reason;
    }

    public boolean overlaps(TimeSlotReservation other) {
        Objects.requireNonNull(other, "other must not be null");
        return from.isBefore(other.to()) && other.from().isBefore(to);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof TimeSlotReservation that)) {
            return false;
        }
        return Objects.equals(from, that.from)
                && Objects.equals(to, that.to)
                && reason == that.reason;
    }

    @Override
    public int hashCode() {
        return Objects.hash(from, to, reason);
    }
}
