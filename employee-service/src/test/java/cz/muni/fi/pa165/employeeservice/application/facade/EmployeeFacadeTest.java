package cz.muni.fi.pa165.employeeservice.application.facade;

import cz.muni.fi.pa165.employeeservice.application.dto.AvailabilityCheckDto;
import cz.muni.fi.pa165.employeeservice.application.dto.CrewDto;
import cz.muni.fi.pa165.employeeservice.application.dto.CrewRequirementsDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeDetailDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeSummaryDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeUserInputDto;
import cz.muni.fi.pa165.employeeservice.application.dto.TimeSlotReservationDto;
import cz.muni.fi.pa165.employeeservice.application.mapper.TimeSlotReservationMapper;
import cz.muni.fi.pa165.employeeservice.application.service.CrewPlanningService;
import cz.muni.fi.pa165.employeeservice.application.service.EmployeeService;
import cz.muni.fi.pa165.employeeservice.application.service.ReservationService;
import cz.muni.fi.pa165.employeeservice.application.service.model.AvailabilityCheck;
import cz.muni.fi.pa165.employeeservice.application.service.model.Crew;
import cz.muni.fi.pa165.employeeservice.application.service.model.CrewRequirements;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlotReservation;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Reason;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeFacadeTest {

    private final Reason defaultReason = Reason.SICK_LEAVE;
    private final TimeSlotReservation defaultSlot = new TimeSlotReservation(
            LocalDateTime.of(2023, 10, 10, 10, 0),
            LocalDateTime.of(2023, 10, 10, 12, 0),
            defaultReason
    );
    private final TimeSlotReservationDto defaultSlotDto = new TimeSlotReservationDto(
            LocalDateTime.of(2023, 10, 10, 10, 0),
            LocalDateTime.of(2023, 10, 10, 12, 0),
            defaultReason
    );
    @Mock
    ReservationService reservationService;
    @Mock
    private EmployeeService employeeService;
    @Mock
    private CrewPlanningService crewPlanningService;
    @InjectMocks
    private EmployeeFacade employeeFacade;
    private Employee defaultEmployee;

    @BeforeEach
    void setUp() {
        defaultEmployee = new Employee(1, "John", "Doe", Status.ACTIVE, Role.PILOT);
        defaultEmployee.addQualification(Qualification.SAFETY_TRAINING);
        defaultEmployee.addLanguage(Language.ENGLISH);
    }

    @Test
    void getAllEmployees_returnsSummaryDtos() {
        when(employeeService.getAll()).thenReturn(List.of(defaultEmployee));

        List<EmployeeSummaryDto> result = employeeFacade.getAllEmployees();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().firstName()).isEqualTo("John");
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
                "John", "Doe", Role.PILOT, Status.ACTIVE,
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
                "John", "Doe", Role.PILOT, Status.ACTIVE,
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
        defaultEmployee.addTimeSlotReservation(defaultSlot);

        when(reservationService.addTimeReservation(eq(1), any(TimeSlotReservation.class))).thenReturn(defaultEmployee);

        EmployeeDetailDto result = employeeFacade.addTimeReservation(1, defaultSlotDto);

        assertThat(result.timeSlotReservationDtos()).hasSize(1);
        verify(reservationService).addTimeReservation(eq(1), any(TimeSlotReservation.class));
    }

    @Test
    void findEligibleCrewMembers_validRequirements_delegatesToPlanningService() {
        CrewRequirementsDto reqDto = new CrewRequirementsDto(
                new TimeSlotReservationDto(
                        LocalDateTime.of(2023, 10, 10, 10, 0),
                        LocalDateTime.of(2023, 10, 10, 12, 0),
                        Reason.TRAINING
                ),
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Language.ENGLISH)
        );

        CrewRequirements mappedRequirements = new CrewRequirements(
                TimeSlotReservationMapper.fromReservationDto(reqDto.timeSlotReservationDto()),
                reqDto.pilotQualifications(),
                reqDto.flightAttendantQualifications(),
                reqDto.crewLanguages()
        );

        Crew crew = new Crew(List.of(defaultEmployee), List.of());

        when(crewPlanningService.findEligibleCrewMembers(any(CrewRequirements.class))).thenReturn(crew);

        CrewDto result = employeeFacade.findEligibleCrewMembers(reqDto);

        assertThat(result).isNotNull();
        verify(crewPlanningService).findEligibleCrewMembers(mappedRequirements);
    }

    @Test
    void checkAvailability_validInput_returnsAvailabilityCheckDto() {
        AvailabilityCheck availabilityCheck = new AvailabilityCheck(true, null);
        when(employeeService.checkEmployeeAvailability(1, defaultSlot)).thenReturn(availabilityCheck);

        AvailabilityCheckDto result = employeeFacade.checkAvailability(1, defaultSlotDto);

        assertThat(result.available()).isTrue();
        verify(employeeService).checkEmployeeAvailability(1, defaultSlot);
    }

    @Test
    void checkAvailability_violationIsMappedToDto() {
        AvailabilityCheck availabilityCheck = new AvailabilityCheck(false, "Employee is terminated");
        when(employeeService.checkEmployeeAvailability(1, defaultSlot)).thenReturn(availabilityCheck);

        AvailabilityCheckDto result = employeeFacade.checkAvailability(1, defaultSlotDto);

        assertThat(result.available()).isFalse();
        assertThat(result.violationReason()).isEqualTo("Employee is terminated");
    }

}
