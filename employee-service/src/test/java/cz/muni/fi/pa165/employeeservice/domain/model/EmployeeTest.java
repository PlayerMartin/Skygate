package cz.muni.fi.pa165.employeeservice.domain.model;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Reason;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.shared.enums.employee.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmployeeTest {
    private final Reason defaultReason = Reason.SICK_LEAVE;
    private final TimeSlotReservation slot1 = new TimeSlotReservation(LocalDateTime.of(2023, 10, 10, 10, 0), LocalDateTime.of(2023, 10, 10, 12, 0), defaultReason);
    private final TimeSlotReservation slot2 = new TimeSlotReservation(LocalDateTime.of(2023, 10, 10, 13, 0), LocalDateTime.of(2023, 10, 10, 15, 0), defaultReason);
    private final TimeSlotReservation overlappingSlot = new TimeSlotReservation(LocalDateTime.of(2023, 10, 10, 11, 0), LocalDateTime.of(2023, 10, 10, 13, 0), defaultReason);
    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = new Employee(1, "John", "Doe", Status.ACTIVE, Role.PILOT);
    }

    @Test
    void createEmployee_validParameters_success() {
        assertThat(employee.getId()).isEqualTo(1);
        assertThat(employee.getFirstName()).isEqualTo("John");
        assertThat(employee.getLastName()).isEqualTo("Doe");
        assertThat(employee.getStatus()).isEqualTo(Status.ACTIVE);
        assertThat(employee.getRole()).isEqualTo(Role.PILOT);
    }

    @Test
    void createEmployee_invalidId_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> new Employee(-1, "John", "Doe", Status.ACTIVE, Role.PILOT))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("id must be positive");
    }

    @Test
    void createEmployee_invalidFirstName_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> new Employee(1, "", "Doe", Status.ACTIVE, Role.PILOT))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("firstName must not be blank");
    }

    @Test
    void addUnavailabilitySlot_nonOverlappingSlot_success() {
        employee.addTimeSlotReservation(slot1);
        employee.addTimeSlotReservation(slot2);

        assertThat(employee.getTimeSlotReservations()).containsExactly(slot1, slot2);
    }

    @Test
    void addUnavailabilitySlot_overlappingSlot_throwsIllegalArgumentException() {
        employee.addTimeSlotReservation(slot1);

        assertThatThrownBy(() -> employee.addTimeSlotReservation(overlappingSlot))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("This TimeSlot is already reserved for this employee");
    }

    @Test
    void addQualification_validQualification_success() {
        employee.addQualification(Qualification.SAFETY_TRAINING);

        assertThat(employee.getQualifications()).containsExactly(Qualification.SAFETY_TRAINING);
    }

    @Test
    void addLanguage_validLanguage_success() {
        employee.addLanguage(Language.ENGLISH);

        assertThat(employee.getLanguages()).containsExactly(Language.ENGLISH);
    }
}
