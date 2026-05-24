package cz.muni.fi.pa165.employeeservice.domain.model;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.shared.enums.employee.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmployeeTest {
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
    void addQualification_validQualification_success() {
        employee.addQualification(Qualification.SAFETY_TRAINING);

        assertThat(employee.getQualifications()).containsExactly(Qualification.SAFETY_TRAINING);
    }

    @Test
    void addLanguage_validLanguage_success() {
        employee.addLanguage(Language.ENGLISH);

        assertThat(employee.getLanguages()).containsExactly(Language.ENGLISH);
    }

    @Test
    void createEmployee_withoutId_success() {
        Employee created = new Employee("Jane", "Doe", Status.ACTIVE, Role.FLIGHT_ATTENDANT);

        assertThat(created.getId()).isNull();
        assertThat(created.getFirstName()).isEqualTo("Jane");
        assertThat(created.getRole()).isEqualTo(Role.FLIGHT_ATTENDANT);
    }

    @Test
    void replaceQualifications_replacesExistingQualifications() {
        employee.addQualification(Qualification.SAFETY_TRAINING);

        employee.replaceQualifications(Set.of(Qualification.CPR_CERTIFICATION));

        assertThat(employee.getQualifications()).containsExactly(Qualification.CPR_CERTIFICATION);
    }

    @Test
    void replaceLanguages_replacesExistingLanguages() {
        employee.addLanguage(Language.ENGLISH);

        employee.replaceLanguages(Set.of(Language.GERMAN));

        assertThat(employee.getLanguages()).containsExactly(Language.GERMAN);
    }
}