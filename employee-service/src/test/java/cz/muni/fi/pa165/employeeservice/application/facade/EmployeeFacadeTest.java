package cz.muni.fi.pa165.employeeservice.application.facade;

import cz.muni.fi.pa165.employeeservice.application.dto.*;
import cz.muni.fi.pa165.employeeservice.application.service.EmployeeService;
import cz.muni.fi.pa165.employeeservice.application.service.PlanningService;
import cz.muni.fi.pa165.employeeservice.application.service.model.Crew;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlot;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Role;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeFacadeTest {

    private final TimeSlot defaultSlot = new TimeSlot(
            LocalDateTime.of(2023, 10, 10, 10, 0),
            LocalDateTime.of(2023, 10, 10, 12, 0)
    );
    private final TimeSlotDto defaultSlotDto = new TimeSlotDto(
            LocalDateTime.of(2023, 10, 10, 10, 0),
            LocalDateTime.of(2023, 10, 10, 12, 0)
    );
    @Mock
    private EmployeeService employeeService;
    @Mock
    private PlanningService planningService;
    @InjectMocks
    private EmployeeFacade employeeFacade;
    private Employee defaultEmployee;

    @BeforeEach
    void setUp() {
        defaultEmployee = new Employee(1, "John", "Doe", Status.ACTIVE, Role.CAPTAIN);
        defaultEmployee.addQualification(Qualification.SAFETY_TRAINING);
        defaultEmployee.addLanguage(Language.ENGLISH);
    }

    @Test
    void getAllEmployees_returnsSummaryDtos() {
        when(employeeService.getAll()).thenReturn(List.of(defaultEmployee));

        List<EmployeeSummaryDto> result = employeeFacade.getAllEmployees();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).firstName()).isEqualTo("John");
    }

    @Test
    void getEmployeeById_existingId_returnsDetailDto() {
        when(employeeService.getById(1)).thenReturn(defaultEmployee);

        EmployeeDetailDto result = employeeFacade.getEmployeeById(1);

        assertThat(result.firstName()).isEqualTo("John");
        assertThat(result.qualifications()).containsExactly(Qualification.SAFETY_TRAINING);
    }

    @Test
    void createEmployee_validInput_returnsDetailDto() {
        EmployeeUserInputDto inputDto = new EmployeeUserInputDto(
                "John", "Doe", Role.CAPTAIN, Status.ACTIVE,
                Set.of(Qualification.SAFETY_TRAINING), Set.of(Language.ENGLISH)
        );

        when(employeeService.create(any(Employee.class))).thenReturn(defaultEmployee);

        EmployeeDetailDto result = employeeFacade.createEmployee(inputDto);

        assertThat(result.id()).isEqualTo(1);
        assertThat(result.firstName()).isEqualTo("John");
        verify(employeeService).create(any(Employee.class));
    }

    @Test
    void updateEmployee_validInput_returnsDetailDto() {
        EmployeeUserInputDto inputDto = new EmployeeUserInputDto(
                "John", "Doe", Role.CAPTAIN, Status.ACTIVE,
                Set.of(Qualification.SAFETY_TRAINING), Set.of(Language.ENGLISH)
        );

        when(employeeService.update(eq(1), any(Employee.class))).thenReturn(defaultEmployee);

        EmployeeDetailDto result = employeeFacade.updateEmployee(1, inputDto);

        assertThat(result.firstName()).isEqualTo("John");
        verify(employeeService).update(eq(1), any(Employee.class));
    }

    @Test
    void deleteEmployee_existingId_delegatesToService() {
        employeeFacade.deleteEmployee(1);

        verify(employeeService).delete(1);
    }

    @Test
    void addUnavailabilitySlot_validSlot_returnsDetailDto() {
        defaultEmployee.addUnavailabilitySlot(defaultSlot);

        when(employeeService.addUnavailabilitySlot(eq(1), any(TimeSlot.class))).thenReturn(defaultEmployee);

        EmployeeDetailDto result = employeeFacade.addUnavailabilitySlot(1, defaultSlotDto);

        assertThat(result.unavailabilitySlots()).hasSize(1);
        verify(employeeService).addUnavailabilitySlot(eq(1), any(TimeSlot.class));
    }

    @Test
    void findEligibleCrew_validRequirements_delegatesToPlanningService() {
        CrewRequirementsDto reqDto = new CrewRequirementsDto(
                LocalDateTime.of(2023, 10, 10, 10, 0),
                LocalDateTime.of(2023, 10, 10, 12, 0),
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Language.ENGLISH)
        );

        Crew crew = new Crew(List.of(defaultEmployee), List.of(), List.of(),
                reqDto.captainQualifications(), reqDto.copilotQualifications(),
                reqDto.flightAttendantQualifications(), reqDto.crewLanguages()
        );

        when(planningService.findEligibleCrew(
                reqDto.from(), reqDto.to(),
                reqDto.captainQualifications(), reqDto.copilotQualifications(),
                reqDto.flightAttendantQualifications(), reqDto.crewLanguages()
        )).thenReturn(crew);

        CrewDto result = employeeFacade.findEligibleCrew(reqDto);

        assertThat(result).isNotNull();
        verify(planningService).findEligibleCrew(
                reqDto.from(), reqDto.to(),
                reqDto.captainQualifications(), reqDto.copilotQualifications(),
                reqDto.flightAttendantQualifications(), reqDto.crewLanguages()
        );
    }

    @Test
    void checkAvailability_validInput_returnsAvailabilityCheckDto() {
        when(planningService.isAvailableInInterval(1, defaultSlotDto.from(), defaultSlotDto.to())).thenReturn(true);

        AvailabilityCheckDto result = employeeFacade.checkAvailability(1, defaultSlotDto);

        assertThat(result.available()).isTrue();
        verify(planningService).isAvailableInInterval(1, defaultSlotDto.from(), defaultSlotDto.to());
    }
}
