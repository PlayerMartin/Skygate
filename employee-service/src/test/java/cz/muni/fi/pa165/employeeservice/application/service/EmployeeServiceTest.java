package cz.muni.fi.pa165.employeeservice.application.service;

import cz.muni.fi.pa165.employeeservice.application.exceptions.EmployeeNotFoundException;
import cz.muni.fi.pa165.employeeservice.application.messaging.EmployeeEventPublisher;
import cz.muni.fi.pa165.employeeservice.application.service.model.AvailabilityCheck;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlotReservation;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Reason;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.employeeservice.domain.repository.EmployeeRepository;
import cz.muni.fi.pa165.shared.enums.employee.Role;
import cz.muni.fi.pa165.shared.messaging.events.employee.EmployeeCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.employee.EmployeeUpdatedEvent;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    private final Reason defaultReason = Reason.SICK_LEAVE;
    private final TimeSlotReservation defaultSlot = new TimeSlotReservation(LocalDateTime.of(2023, 10, 10, 10, 0),
            LocalDateTime.of(2023, 10, 10, 12, 0), defaultReason);

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeEventPublisher eventPublisher;

    @InjectMocks
    private EmployeeService employeeService;

    @InjectMocks
    private ReservationService reservationService;

    private Employee defaultEmployee;

    @BeforeEach
    void setUp() {
        defaultEmployee = new Employee(1, "John", "Doe", Status.ACTIVE, Role.PILOT);
    }

    @Test
    void getById_existingEmployee_returnsEmployee() {
        when(employeeRepository.getById(1)).thenReturn(Optional.of(defaultEmployee));

        Employee result = employeeService.getById(1);

        assertThat(result).isEqualTo(defaultEmployee);
    }

    @Test
    void getById_nonExistingEmployee_throwsEmployeeNotFoundException() {
        when(employeeRepository.getById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getById(999))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void getAll_returnsListOfEmployees() {
        Employee employee2 = new Employee(2, "Jane", "Doe", Status.ACTIVE, Role.PILOT);
        when(employeeRepository.getAll()).thenReturn(List.of(defaultEmployee, employee2));

        List<Employee> result = employeeService.getAll();

        assertThat(result).containsExactly(defaultEmployee, employee2);
    }

    @Test
    void create_savesEmployeeAndPublishesEvent() {
        when(employeeRepository.create(defaultEmployee)).thenReturn(defaultEmployee);

        Employee result = employeeService.create(defaultEmployee);

        assertThat(result).isEqualTo(defaultEmployee);
        verify(employeeRepository).create(defaultEmployee);
        verify(eventPublisher).publishEmployeeCreated(any(EmployeeCreatedEvent.class));
    }

    @Test
    void update_validEmployee_updatesEmployeeAndPublishesEvent() {
        Employee updateData = new Employee("Johnny", "Doe", Status.ACTIVE, Role.PILOT);
        when(employeeRepository.getById(1)).thenReturn(Optional.of(defaultEmployee));
        when(employeeRepository.update(eq(1), any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(1));

        Employee result = employeeService.update(1, updateData);

        assertThat(result.getId()).isEqualTo(1);
        assertThat(result.getFirstName()).isEqualTo("Johnny");
        verify(employeeRepository).update(eq(1), any(Employee.class));
        verify(eventPublisher).publishEmployeeUpdated(any(EmployeeUpdatedEvent.class));
    }

    @Test
    void update_nonExistingEmployee_throwsEmployeeNotFoundException() {
        Employee updateData = new Employee("Johnny", "Doe", Status.ACTIVE, Role.PILOT);
        when(employeeRepository.getById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.update(999, updateData))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    void delete_existingEmployee_success() {
        when(employeeRepository.delete(1)).thenReturn(true);

        employeeService.delete(1);

        verify(employeeRepository).delete(1);
    }

    @Test
    void delete_nonExistingEmployee_throwsEmployeeNotFoundException() {
        when(employeeRepository.delete(999)).thenReturn(false);

        assertThatThrownBy(() -> employeeService.delete(999))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    void addTimeSlotReservation_existingEmployee_addsReservationAndSaves() {
        when(employeeRepository.getById(1)).thenReturn(Optional.of(defaultEmployee));
        when(employeeRepository.update(eq(1), any(Employee.class))).thenReturn(defaultEmployee);

        Employee result = reservationService.addTimeReservation(1, defaultSlot);

        assertThat(result.getTimeSlotReservations()).contains(defaultSlot);
        verify(employeeRepository).update(1, defaultEmployee);
    }

    @Test
    void checkEmployeeAvailability_employeeAvailable_returnsAvailableTrue() {
        when(employeeRepository.getById(1)).thenReturn(Optional.of(defaultEmployee));

        AvailabilityCheck result = employeeService.checkEmployeeAvailability(1, defaultSlot);

        assertThat(result.available()).isTrue();
        assertThat(result.violationReason()).isNull();
    }

    @Test
    void checkEmployeeAvailability_employeeTerminated_returnsAvailableFalseWithReason() {
        Employee terminatedEmployee = new Employee(1, "John", "Doe", Status.TERMINATED, Role.PILOT);
        when(employeeRepository.getById(1)).thenReturn(Optional.of(terminatedEmployee));

        AvailabilityCheck result = employeeService.checkEmployeeAvailability(1, defaultSlot);

        assertThat(result.available()).isFalse();
        assertThat(result.violationReason()).isEqualTo("Employee is terminated");
    }

    @Test
    void checkEmployeeAvailability_employeeHasOverlappingReservation_returnsAvailableFalseWithReason() {
        defaultEmployee.addTimeSlotReservation(new TimeSlotReservation(
                LocalDateTime.of(2023, 10, 10, 9, 0),
                LocalDateTime.of(2023, 10, 10, 11, 0),
                Reason.SICK_LEAVE
        ));
        when(employeeRepository.getById(1)).thenReturn(Optional.of(defaultEmployee));

        AvailabilityCheck result = employeeService.checkEmployeeAvailability(1, defaultSlot);

        assertThat(result.available()).isFalse();
        assertThat(result.violationReason()).isEqualTo("This time slot is already reserved for this employee");
    }

    @Test
    void checkEmployeeAvailability_employeeNotFound_throwsEmployeeNotFoundException() {
        when(employeeRepository.getById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.checkEmployeeAvailability(1, defaultSlot))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    void update_copiesCollectionsAndReservations() {
        when(employeeRepository.getById(1)).thenReturn(Optional.of(defaultEmployee));
        when(employeeRepository.update(eq(1), any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(1));

        Employee updateData = new Employee("Johnny", "Roe", Status.ON_LEAVE, Role.FLIGHT_ATTENDANT);
        updateData.replaceQualifications(Set.of(Qualification.CPR_CERTIFICATION));
        updateData.replaceLanguages(Set.of(Language.GERMAN));
        TimeSlotReservation vacation = new TimeSlotReservation(
                LocalDateTime.of(2023, 10, 11, 8, 0),
                LocalDateTime.of(2023, 10, 11, 12, 0),
                Reason.VACATION
        );
        updateData.addTimeSlotReservation(vacation);

        Employee result = employeeService.update(1, updateData);

        assertThat(result.getId()).isEqualTo(1);
        assertThat(result.getFirstName()).isEqualTo("Johnny");
        assertThat(result.getLastName()).isEqualTo("Roe");
        assertThat(result.getStatus()).isEqualTo(Status.ON_LEAVE);
        assertThat(result.getRole()).isEqualTo(Role.FLIGHT_ATTENDANT);
        assertThat(result.getQualifications()).containsExactly(Qualification.CPR_CERTIFICATION);
        assertThat(result.getLanguages()).containsExactly(Language.GERMAN);
        assertThat(result.getTimeSlotReservations()).containsExactly(vacation);
    }

    @Test
    void checkEmployeeAvailability_missingMandatoryRest_returnsViolation() {
        defaultEmployee.addTimeSlotReservation(new TimeSlotReservation(
                LocalDateTime.of(2023, 10, 10, 0, 0),
                LocalDateTime.of(2023, 10, 10, 8, 0),
                Reason.WORK
        ));
        TimeSlotReservation nextWork = new TimeSlotReservation(
                LocalDateTime.of(2023, 10, 10, 15, 0),
                LocalDateTime.of(2023, 10, 10, 18, 0),
                Reason.WORK
        );
        when(employeeRepository.getById(1)).thenReturn(Optional.of(defaultEmployee));

        AvailabilityCheck result = employeeService.checkEmployeeAvailability(1, nextWork);

        assertThat(result.available()).isFalse();
        assertThat(result.violationReason())
                .isEqualTo("Employee does not have required mandatory rest before this reservation");
    }

    @Test
    void checkEmployeeAvailability_nullEmployeeId_throwsNullPointerException() {
        assertThatThrownBy(() -> employeeService.checkEmployeeAvailability(null, defaultSlot))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("employee must not be null");
    }

    @Test
    void checkEmployeeAvailability_nullReservation_throwsNullPointerException() {
        assertThatThrownBy(() -> employeeService.checkEmployeeAvailability(1, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("timeSlot must not be null");
    }
}