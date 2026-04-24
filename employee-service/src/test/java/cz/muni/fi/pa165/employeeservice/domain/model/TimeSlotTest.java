package cz.muni.fi.pa165.employeeservice.domain.model;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Reason;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TimeSlotTest {

    private final LocalDateTime defaultFrom = LocalDateTime.of(2023, 10, 10, 10, 0);
    private final LocalDateTime defaultTo = LocalDateTime.of(2023, 10, 10, 12, 0);
    private final Reason defaultReason = Reason.SICK_LEAVE;
    private TimeSlotReservation defaultSlot;

    @BeforeEach
    void setUp() {
        defaultSlot = new TimeSlotReservation(defaultFrom, defaultTo, Reason.SICK_LEAVE);
    }

    @Test
    void createTimeSlot_validDates_success() {
        assertThat(defaultSlot.from()).isEqualTo(defaultFrom);
        assertThat(defaultSlot.to()).isEqualTo(defaultTo);
    }

    @Test
    void createTimeSlot_nullFrom_throwsNullPointerException() {
        assertThatThrownBy(() -> new TimeSlotReservation(null, defaultTo, defaultReason))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("from must not be null");
    }

    @Test
    void createTimeSlot_nullTo_throwsNullPointerException() {
        assertThatThrownBy(() -> new TimeSlotReservation(defaultFrom, null, defaultReason))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("to must not be null");
    }

    @Test
    void createTimeSlot_fromAfterTo_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> new TimeSlotReservation(defaultTo, defaultFrom, defaultReason))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("from must be before to");
    }

    @Test
    void overlaps_overlappingSlots_returnsTrue() {
        boolean overlaps = defaultSlot.overlaps(
                new TimeSlotReservation(
                        LocalDateTime.of(2023, 10, 10, 11, 0),
                        LocalDateTime.of(2023, 10, 10, 13, 0), defaultReason)
        );

        assertThat(overlaps).isTrue();
    }

    @Test
    void overlaps_nonOverlappingSlots_returnsFalse() {
        boolean overlaps = defaultSlot.overlaps(
                new TimeSlotReservation(
                        LocalDateTime.of(2023, 10, 10, 12, 0),
                        LocalDateTime.of(2023, 10, 10, 13, 0), defaultReason)
        );

        assertThat(overlaps).isFalse();
    }

    @Test
    void createTimeSlot_nullReason_throwsNullPointerException() {
        assertThatThrownBy(() -> new TimeSlotReservation(defaultFrom, defaultTo, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("reason must not be null");
    }

    @Test
    void overlaps_nullOther_throwsNullPointerException() {
        assertThatThrownBy(() -> defaultSlot.overlaps(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("other must not be null");
    }

    @Test
    void equalsAndHashCode_sameValues_areEqual() {
        TimeSlotReservation same = new TimeSlotReservation(defaultFrom, defaultTo, defaultReason);

        assertThat(same).isEqualTo(defaultSlot);
        assertThat(same.hashCode()).isEqualTo(defaultSlot.hashCode());
    }

}
