package cz.muni.fi.pa165.employeeservice.application.service;

import cz.muni.fi.pa165.employeeservice.application.exceptions.EmployeeNotFoundException;
import cz.muni.fi.pa165.employeeservice.application.service.model.Crew;
import cz.muni.fi.pa165.employeeservice.application.service.model.CrewRequirements;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlotReservation;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Reason;
//import cz.muni.fi.pa165.employeeservice.domain.model.enums.Role;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.employeeservice.domain.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import cz.muni.fi.pa165.shared.enums.employee.Role;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlanningServiceTest {

    private final TimeSlotReservation reservation = new TimeSlotReservation(
            LocalDateTime.of(2023, 10, 10, 10, 0),
            LocalDateTime.of(2023, 10, 10, 12, 0),
            Reason.TRAINING
    );

    @Mock
    private EmployeeRepository employeeRepository;
    @InjectMocks
    private PlanningService planningService;

    private Employee pilot;
    private Employee flightAttendant;

    @BeforeEach
    void setUp() {
        pilot = new Employee(1, "John", "Cap", Status.ACTIVE, Role.PILOT);
        pilot.addQualification(Qualification.SAFETY_TRAINING);
        pilot.addLanguage(Language.ENGLISH);

        flightAttendant = new Employee(2, "Alice", "FA", Status.ACTIVE, Role.FLIGHT_ATTENDANT);
        flightAttendant.addQualification(Qualification.SAFETY_TRAINING);
        flightAttendant.addLanguage(Language.ENGLISH);
    }

    @Test
    void isEmployeeAvailableInTimeSlot_employeeAvailable_returnsTrue() {
        when(employeeRepository.getById(1)).thenReturn(Optional.of(pilot));

        boolean result = planningService.isEmployeeAvailableInTimeSlot(1, reservation);

        assertThat(result).isTrue();
    }

    @Test
    void isEmployeeAvailableInTimeSlot_employeeTerminated_returnsFalse() {
        Employee terminatedEmployee = new Employee(1, "John", "Doe", Status.TERMINATED, Role.PILOT);
        when(employeeRepository.getById(1)).thenReturn(Optional.of(terminatedEmployee));

        boolean result = planningService.isEmployeeAvailableInTimeSlot(1, reservation);

        assertThat(result).isFalse();
    }

    @Test
    void isEmployeeAvailableInTimeSlot_employeeHasOverlappingReservation_returnsFalse() {
        pilot.addTimeSlotReservation(new TimeSlotReservation(
                LocalDateTime.of(2023, 10, 10, 9, 0),
                LocalDateTime.of(2023, 10, 10, 11, 0),
                Reason.SICK_LEAVE
        ));
        when(employeeRepository.getById(1)).thenReturn(Optional.of(pilot));

        boolean result = planningService.isEmployeeAvailableInTimeSlot(1, reservation);

        assertThat(result).isFalse();
    }

    @Test
    void isEmployeeAvailableInTimeSlot_employeeNotFound_throwsEmployeeNotFoundException() {
        when(employeeRepository.getById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> planningService.isEmployeeAvailableInTimeSlot(1, reservation))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    void findEligibleCrewMembers_validRequirements_returnsEligibleCrew() {
        when(employeeRepository.getAll()).thenReturn(List.of(pilot, flightAttendant));
        when(employeeRepository.getById(1)).thenReturn(Optional.of(pilot));
        when(employeeRepository.getById(2)).thenReturn(Optional.of(flightAttendant));

        CrewRequirements requirements = new CrewRequirements(
                reservation,
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Language.ENGLISH)
        );

        Crew crew = planningService.findEligibleCrewMembers(requirements);

        assertThat(crew.pilots()).containsExactly(pilot);
        assertThat(crew.flightAttendants()).containsExactly(flightAttendant);
    }
}
