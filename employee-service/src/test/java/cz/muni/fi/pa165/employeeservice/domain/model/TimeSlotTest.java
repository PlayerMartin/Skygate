package cz.muni.fi.pa165.employeeservice.domain.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TimeSlotTest {

    private final LocalDateTime defaultFrom = LocalDateTime.of(2023, 10, 10, 10, 0);
    private final LocalDateTime defaultTo = LocalDateTime.of(2023, 10, 10, 12, 0);
    private TimeSlot defaultSlot;

    @BeforeEach
    void setUp() {
        defaultSlot = new TimeSlot(defaultFrom, defaultTo);
    }

    @Test
    void createTimeSlot_validDates_success() {
        assertThat(defaultSlot.from()).isEqualTo(defaultFrom);
        assertThat(defaultSlot.to()).isEqualTo(defaultTo);
    }

    @Test
    void createTimeSlot_nullFrom_throwsNullPointerException() {
        assertThatThrownBy(() -> new TimeSlot(null, defaultTo))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("from must not be null");
    }

    @Test
    void createTimeSlot_nullTo_throwsNullPointerException() {
        assertThatThrownBy(() -> new TimeSlot(defaultFrom, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("to must not be null");
    }

    @Test
    void createTimeSlot_fromAfterTo_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> new TimeSlot(defaultTo, defaultFrom))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("from must be before to");
    }

    @Test
    void overlaps_overlappingSlots_returnsTrue() {
        boolean overlaps = defaultSlot.overlaps(
                LocalDateTime.of(2023, 10, 10, 11, 0),
                LocalDateTime.of(2023, 10, 10, 13, 0)
        );

        assertThat(overlaps).isTrue();
    }

    @Test
    void overlaps_nonOverlappingSlots_returnsFalse() {
        boolean overlaps = defaultSlot.overlaps(
                LocalDateTime.of(2023, 10, 10, 12, 0),
                LocalDateTime.of(2023, 10, 10, 13, 0)
        );

        assertThat(overlaps).isFalse();
    }
}
