package cz.muni.fi.pa165.employeeservice.application.service;

import cz.muni.fi.pa165.employeeservice.application.exceptions.EmployeeNotFoundException;
import cz.muni.fi.pa165.employeeservice.application.exceptions.ReservationException;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlotReservation;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = new Employee(1, "John", "Doe", Status.ACTIVE, Role.PILOT);
    }

    @Test
    void addTimeReservation_employeeNotFound_throwsEmployeeNotFoundException() {
        when(employeeRepository.getById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.addTimeReservation(
                99,
                new TimeSlotReservation(
                        LocalDateTime.of(2026, 5, 1, 8, 0),
                        LocalDateTime.of(2026, 5, 1, 12, 0),
                        Reason.WORK
                )))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void addTimeReservation_overlappingReservation_throwsReservationException() {
        employee.addTimeSlotReservation(new TimeSlotReservation(
                LocalDateTime.of(2026, 5, 1, 8, 0),
                LocalDateTime.of(2026, 5, 1, 12, 0),
                Reason.SICK_LEAVE
        ));
        when(employeeRepository.getById(1)).thenReturn(Optional.of(employee));

        assertThatThrownBy(() -> reservationService.addTimeReservation(
                1,
                new TimeSlotReservation(
                        LocalDateTime.of(2026, 5, 1, 11, 0),
                        LocalDateTime.of(2026, 5, 1, 13, 0),
                        Reason.TRAINING
                )))
                .isInstanceOf(ReservationException.class)
                .hasMessageContaining("already reserved");
    }

    @Test
    void addTimeReservation_workReservation_addsMandatoryRestAndPersistsEmployee() {
        TimeSlotReservation work = new TimeSlotReservation(
                LocalDateTime.of(2026, 5, 1, 8, 0),
                LocalDateTime.of(2026, 5, 1, 16, 0),
                Reason.WORK
        );
        TimeSlotReservation expectedRest = new TimeSlotReservation(
                LocalDateTime.of(2026, 5, 1, 16, 0),
                LocalDateTime.of(2026, 5, 2, 4, 0),
                Reason.REST
        );

        when(employeeRepository.getById(1)).thenReturn(Optional.of(employee));
        when(employeeRepository.update(eq(1), any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(1));

        Employee result = reservationService.addTimeReservation(1, work);

        assertThat(result.getTimeSlotReservations()).containsExactly(work, expectedRest);
        verify(employeeRepository).update(eq(1), any(Employee.class));
    }

    @Test
    void addTimeReservation_nonWorkReservation_doesNotAddMandatoryRest() {
        TimeSlotReservation vacation = new TimeSlotReservation(
                LocalDateTime.of(2026, 5, 1, 8, 0),
                LocalDateTime.of(2026, 5, 1, 16, 0),
                Reason.VACATION
        );

        when(employeeRepository.getById(1)).thenReturn(Optional.of(employee));
        when(employeeRepository.update(eq(1), any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(1));

        Employee result = reservationService.addTimeReservation(1, vacation);

        assertThat(result.getTimeSlotReservations()).containsExactly(vacation);
    }

    @Test
    void addTimeReservation_continuesMandatoryRestAfterNonWorkReservation() {
        employee.addTimeSlotReservation(new TimeSlotReservation(
                LocalDateTime.of(2026, 5, 1, 20, 0),
                LocalDateTime.of(2026, 5, 1, 22, 0),
                Reason.VACATION
        ));

        TimeSlotReservation work = new TimeSlotReservation(
                LocalDateTime.of(2026, 5, 1, 8, 0),
                LocalDateTime.of(2026, 5, 1, 16, 0),
                Reason.WORK
        );

        when(employeeRepository.getById(1)).thenReturn(Optional.of(employee));
        when(employeeRepository.update(eq(1), any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(1));

        Employee result = reservationService.addTimeReservation(1, work);

        assertThat(result.getTimeSlotReservations()).contains(
                new TimeSlotReservation(
                        LocalDateTime.of(2026, 5, 1, 16, 0),
                        LocalDateTime.of(2026, 5, 1, 20, 0),
                        Reason.REST
                ),
                new TimeSlotReservation(
                        LocalDateTime.of(2026, 5, 1, 22, 0),
                        LocalDateTime.of(2026, 5, 2, 4, 0),
                        Reason.REST
                )
        );
    }


    @Test
    void findReservationViolation_terminatedEmployee_returnsMessage() {
        Employee terminated = new Employee(1, "John", "Doe", Status.TERMINATED, Role.PILOT);

        Optional<String> result = ReservationService.findReservationViolation(
                terminated,
                new TimeSlotReservation(
                        LocalDateTime.of(2026, 5, 1, 8, 0),
                        LocalDateTime.of(2026, 5, 1, 12, 0),
                        Reason.WORK
                )
        );

        assertThat(result).contains("Employee is terminated");
    }

    @Test
    void findReservationViolation_missingRestBefore_returnsMessage() {
        employee.addTimeSlotReservation(new TimeSlotReservation(
                LocalDateTime.of(2026, 5, 1, 0, 0),
                LocalDateTime.of(2026, 5, 1, 8, 0),
                Reason.WORK
        ));

        Optional<String> result = ReservationService.findReservationViolation(
                employee,
                new TimeSlotReservation(
                        LocalDateTime.of(2026, 5, 1, 15, 0),
                        LocalDateTime.of(2026, 5, 1, 18, 0),
                        Reason.WORK
                )
        );

        assertThat(result).contains("Employee does not have required mandatory rest before this reservation");
    }

    @Test
    void findReservationViolation_missingRestAfter_returnsMessage() {
        employee.addTimeSlotReservation(new TimeSlotReservation(
                LocalDateTime.of(2026, 5, 2, 0, 0),
                LocalDateTime.of(2026, 5, 2, 6, 0),
                Reason.TRAINING
        ));

        Optional<String> result = ReservationService.findReservationViolation(
                employee,
                new TimeSlotReservation(
                        LocalDateTime.of(2026, 5, 1, 16, 0),
                        LocalDateTime.of(2026, 5, 1, 20, 0),
                        Reason.WORK
                )
        );

        assertThat(result).contains("Employee would not have required mandatory rest after this reservation");
    }

    @Test
    void addTimeReservation_whenVacationStartsAtWorkEnd_addsRemainingRestAfterVacation() {
        employee.addTimeSlotReservation(new TimeSlotReservation(
                LocalDateTime.of(2026, 5, 1, 16, 0),
                LocalDateTime.of(2026, 5, 1, 18, 0),
                Reason.VACATION
        ));

        TimeSlotReservation work = new TimeSlotReservation(
                LocalDateTime.of(2026, 5, 1, 8, 0),
                LocalDateTime.of(2026, 5, 1, 16, 0),
                Reason.WORK
        );

        when(employeeRepository.getById(1)).thenReturn(Optional.of(employee));
        when(employeeRepository.update(eq(1), any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(1));

        Employee result = reservationService.addTimeReservation(1, work);

        assertThat(result.getTimeSlotReservations()).contains(
                new TimeSlotReservation(
                        LocalDateTime.of(2026, 5, 1, 18, 0),
                        LocalDateTime.of(2026, 5, 2, 4, 0),
                        Reason.REST
                )
        );
    }

    @Test
    void findReservationViolation_previousWorkBeforeVacationStillRequiresFullRest() {
        employee.addTimeSlotReservation(new TimeSlotReservation(
                LocalDateTime.of(2026, 5, 1, 8, 0),
                LocalDateTime.of(2026, 5, 1, 16, 0),
                Reason.WORK
        ));
        employee.addTimeSlotReservation(new TimeSlotReservation(
                LocalDateTime.of(2026, 5, 1, 16, 0),
                LocalDateTime.of(2026, 5, 1, 18, 0),
                Reason.VACATION
        ));

        Optional<String> result = ReservationService.findReservationViolation(
                employee,
                new TimeSlotReservation(
                        LocalDateTime.of(2026, 5, 1, 20, 0),
                        LocalDateTime.of(2026, 5, 1, 22, 0),
                        Reason.WORK
                )
        );

        assertThat(result).contains("Employee does not have required mandatory rest before this reservation");
    }

    @Test
    void findReservationViolation_nextWorkAfterVacationInsideRestWindowReturnsViolation() {
        employee.addTimeSlotReservation(new TimeSlotReservation(
                LocalDateTime.of(2026, 5, 1, 18, 0),
                LocalDateTime.of(2026, 5, 1, 20, 0),
                Reason.VACATION
        ));
        employee.addTimeSlotReservation(new TimeSlotReservation(
                LocalDateTime.of(2026, 5, 1, 22, 0),
                LocalDateTime.of(2026, 5, 2, 0, 0),
                Reason.WORK
        ));

        Optional<String> result = ReservationService.findReservationViolation(
                employee,
                new TimeSlotReservation(
                        LocalDateTime.of(2026, 5, 1, 8, 0),
                        LocalDateTime.of(2026, 5, 1, 16, 0),
                        Reason.WORK
                )
        );

        assertThat(result).contains("Employee would not have required mandatory rest after this reservation");
    }


}
