package cz.muni.fi.pa165.employeeservice.application.service;

import cz.muni.fi.pa165.employeeservice.application.exceptions.EmployeeNotFoundException;
import cz.muni.fi.pa165.employeeservice.application.service.model.Crew;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlot;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Role;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.employeeservice.domain.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlanningServiceTest {

    private final LocalDateTime from = LocalDateTime.of(2023, 10, 10, 10, 0);
    private final LocalDateTime to = LocalDateTime.of(2023, 10, 10, 12, 0);
    @Mock
    private EmployeeRepository employeeRepository;
    @InjectMocks
    private PlanningService planningService;
    private Employee captain;
    private Employee copilot;
    private Employee flightAttendant;

    @BeforeEach
    void setUp() {
        captain = new Employee(1, "John", "Cap", Status.ACTIVE, Role.CAPTAIN);
        captain.addQualification(Qualification.SAFETY_TRAINING);
        captain.addLanguage(Language.ENGLISH);

        copilot = new Employee(2, "Jane", "Cop", Status.ACTIVE, Role.COPILOT);
        copilot.addQualification(Qualification.SAFETY_TRAINING);
        copilot.addLanguage(Language.ENGLISH);

        flightAttendant = new Employee(3, "Alice", "FA", Status.ACTIVE, Role.FLIGHT_ATTENDANT);
        flightAttendant.addQualification(Qualification.SAFETY_TRAINING);
        flightAttendant.addLanguage(Language.ENGLISH);
    }

    @Test
    void isAvailableInInterval_employeeAvailable_returnsTrue() {
        when(employeeRepository.getById(1)).thenReturn(Optional.of(captain));

        boolean result = planningService.isAvailableInInterval(1, from, to);

        assertThat(result).isTrue();
    }

    @Test
    void isAvailableInInterval_employeeTerminated_returnsFalse() {
        Employee terminatedEmployee = new Employee(1, "John", "Doe", Status.TERMINATED, Role.CAPTAIN);
        when(employeeRepository.getById(1)).thenReturn(Optional.of(terminatedEmployee));

        boolean result = planningService.isAvailableInInterval(1, from, to);

        assertThat(result).isFalse();
    }

    @Test
    void isAvailableInInterval_employeeHasOverlappingSlot_returnsFalse() {
        captain.addUnavailabilitySlot(new TimeSlot(
                LocalDateTime.of(2023, 10, 10, 9, 0),
                LocalDateTime.of(2023, 10, 10, 11, 0)
        ));
        when(employeeRepository.getById(1)).thenReturn(Optional.of(captain));

        boolean result = planningService.isAvailableInInterval(1, from, to);

        assertThat(result).isFalse();
    }

    @Test
    void isAvailableInInterval_invalidInterval_returnsFalse() {
        boolean result = planningService.isAvailableInInterval(1, to, from);

        assertThat(result).isFalse();
    }

    @Test
    void isAvailableInInterval_employeeNotFound_throwsEmployeeNotFoundException() {
        when(employeeRepository.getById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> planningService.isAvailableInInterval(1, from, to))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    void findEligibleCrew_validRequirements_returnsEligibleCrew() {
        when(employeeRepository.getAll()).thenReturn(List.of(captain, copilot, flightAttendant));
        when(employeeRepository.getById(1)).thenReturn(Optional.of(captain));
        when(employeeRepository.getById(2)).thenReturn(Optional.of(copilot));
        when(employeeRepository.getById(3)).thenReturn(Optional.of(flightAttendant));

        Crew crew = planningService.findEligibleCrew(
                from, to,
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Language.ENGLISH)
        );

        assertThat(crew.captains()).containsExactly(captain);
        assertThat(crew.copilots()).containsExactly(copilot);
        assertThat(crew.flightAttendants()).containsExactly(flightAttendant);
    }
}
