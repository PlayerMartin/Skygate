package cz.muni.fi.pa165.employeeservice.application.service;

import cz.muni.fi.pa165.employeeservice.application.service.model.Crew;
import cz.muni.fi.pa165.employeeservice.application.service.model.CrewRequirements;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlotReservation;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Reason;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.employeeservice.domain.repository.EmployeeRepository;
import cz.muni.fi.pa165.shared.enums.employee.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class CrewPlanningServiceTest {

    private final TimeSlotReservation reservation = new TimeSlotReservation(
            LocalDateTime.of(2023, 10, 10, 10, 0),
            LocalDateTime.of(2023, 10, 10, 12, 0),
            Reason.TRAINING
    );

    @Mock
    private EmployeeRepository employeeRepository;
    @InjectMocks
    private CrewPlanningService crewPlanningService;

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
    void findEligibleCrewMembers_validRequirements_returnsEligibleCrew() {
        when(employeeRepository.getAll()).thenReturn(List.of(pilot, flightAttendant));

        CrewRequirements requirements = new CrewRequirements(
                reservation,
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Language.ENGLISH)
        );

        Crew crew = crewPlanningService.findEligibleCrewMembers(requirements);

        assertThat(crew.pilots()).containsExactly(pilot);
        assertThat(crew.flightAttendants()).containsExactly(flightAttendant);
    }

    @Test
    void findEligibleCrewMembers_excludesBusyTerminatedAndUnqualifiedEmployees() {
        Employee terminatedPilot = new Employee(3, "Tom", "Terminated", Status.TERMINATED, Role.PILOT);
        terminatedPilot.addQualification(Qualification.SAFETY_TRAINING);
        terminatedPilot.addLanguage(Language.ENGLISH);

        Employee busyPilot = new Employee(4, "Busy", "Pilot", Status.ACTIVE, Role.PILOT);
        busyPilot.addQualification(Qualification.SAFETY_TRAINING);
        busyPilot.addLanguage(Language.ENGLISH);
        busyPilot.addTimeSlotReservation(reservation);

        Employee unqualifiedAttendant = new Employee(5, "Una", "Qualified", Status.ACTIVE, Role.FLIGHT_ATTENDANT);
        unqualifiedAttendant.addLanguage(Language.ENGLISH);

        when(employeeRepository.getAll()).thenReturn(List.of(
                pilot, flightAttendant, terminatedPilot, busyPilot, unqualifiedAttendant
        ));

        CrewRequirements requirements = new CrewRequirements(
                reservation,
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Language.ENGLISH)
        );

        Crew crew = crewPlanningService.findEligibleCrewMembers(requirements);

        assertThat(crew.pilots()).containsExactly(pilot);
        assertThat(crew.flightAttendants()).containsExactly(flightAttendant);
    }

    @Test
    void findEligibleCrewMembers_returnsEmployeesSortedByLastNameThenFirstNameThenId() {
        Employee adamsOne = new Employee(1, "Zoe", "Adams", Status.ACTIVE, Role.PILOT);
        adamsOne.addQualification(Qualification.SAFETY_TRAINING);
        adamsOne.addLanguage(Language.ENGLISH);

        Employee adamsTwo = new Employee(2, "Zoe", "Adams", Status.ACTIVE, Role.PILOT);
        adamsTwo.addQualification(Qualification.SAFETY_TRAINING);
        adamsTwo.addLanguage(Language.ENGLISH);

        Employee brown = new Employee(3, "Adam", "Brown", Status.ACTIVE, Role.PILOT);
        brown.addQualification(Qualification.SAFETY_TRAINING);
        brown.addLanguage(Language.ENGLISH);

        when(employeeRepository.getAll()).thenReturn(List.of(brown, adamsTwo, adamsOne));

        CrewRequirements requirements = new CrewRequirements(
                reservation,
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Language.ENGLISH)
        );

        Crew crew = crewPlanningService.findEligibleCrewMembers(requirements);

        assertThat(crew.pilots()).containsExactly(adamsOne, adamsTwo, brown);
        assertThat(crew.flightAttendants()).isEmpty();
    }

    @Test
    void findEligibleCrewMembers_nullRequirements_throwsNullPointerException() {
        assertThatThrownBy(() -> crewPlanningService.findEligibleCrewMembers(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("crewRequirements must not be null");
    }


}
