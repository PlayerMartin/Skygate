package cz.muni.fi.pa165.employeeservice.domain.model;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Role;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmployeeTest {

    private final TimeSlot slot1 = new TimeSlot(LocalDateTime.of(2023, 10, 10, 10, 0), LocalDateTime.of(2023, 10, 10, 12, 0));
    private final TimeSlot slot2 = new TimeSlot(LocalDateTime.of(2023, 10, 10, 13, 0), LocalDateTime.of(2023, 10, 10, 15, 0));
    private final TimeSlot overlappingSlot = new TimeSlot(LocalDateTime.of(2023, 10, 10, 11, 0), LocalDateTime.of(2023, 10, 10, 13, 0));
    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = new Employee(1, "John", "Doe", Status.ACTIVE, Role.CAPTAIN);
    }

    @Test
    void createEmployee_validParameters_success() {
        assertThat(employee.getId()).isEqualTo(1);
        assertThat(employee.getFirstName()).isEqualTo("John");
        assertThat(employee.getLastName()).isEqualTo("Doe");
        assertThat(employee.getStatus()).isEqualTo(Status.ACTIVE);
        assertThat(employee.getRole()).isEqualTo(Role.CAPTAIN);
    }

    @Test
    void createEmployee_invalidId_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> new Employee(-1, "John", "Doe", Status.ACTIVE, Role.CAPTAIN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("id must be positive");
    }

    @Test
    void createEmployee_invalidFirstName_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> new Employee(1, "", "Doe", Status.ACTIVE, Role.CAPTAIN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("firstName must not be blank");
    }

    @Test
    void addUnavailabilitySlot_nonOverlappingSlot_success() {
        employee.addUnavailabilitySlot(slot1);
        employee.addUnavailabilitySlot(slot2);

        assertThat(employee.getUnavailabilitySlots()).containsExactly(slot1, slot2);
    }

    @Test
    void addUnavailabilitySlot_overlappingSlot_throwsIllegalArgumentException() {
        employee.addUnavailabilitySlot(slot1);

        assertThatThrownBy(() -> employee.addUnavailabilitySlot(overlappingSlot))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("TimeSlot overlap for this employee");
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
