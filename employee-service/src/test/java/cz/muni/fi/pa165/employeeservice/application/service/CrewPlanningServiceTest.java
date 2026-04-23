package cz.muni.fi.pa165.employeeservice.application.service;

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
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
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

}
