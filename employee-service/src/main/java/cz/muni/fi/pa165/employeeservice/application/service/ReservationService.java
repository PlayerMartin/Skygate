package cz.muni.fi.pa165.employeeservice.application.service;

import cz.muni.fi.pa165.employeeservice.application.exceptions.EmployeeNotFoundException;
import cz.muni.fi.pa165.employeeservice.application.exceptions.ReservationException;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlotReservation;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Reason;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.employeeservice.domain.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;

/**
 *
 * @author Vladimir Borek
 */
@Service
@Transactional()
public class ReservationService {
    private static final Duration MANDATORY_REST_DURATION = Duration.ofHours(12);
    private final EmployeeRepository employeeRepository;

    public ReservationService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public Employee addTimeReservation(Integer employeeId, TimeSlotReservation newTimeSlotReservation) {
        Objects.requireNonNull(employeeId, "employeeId must not be null");
        Objects.requireNonNull(newTimeSlotReservation, "newTimeSlotReservation must not be null");

        Employee employee = employeeRepository.getById(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId));

        findReservationViolation(employee, newTimeSlotReservation).ifPresent(message -> {
            throw new ReservationException(message);
        });

        employee.addTimeSlotReservation(newTimeSlotReservation);

        if (requiresMandatoryRest(newTimeSlotReservation.reason())) {
            addMandatoryRestReservation(newTimeSlotReservation, employee);
        }
        return employeeRepository.update(employeeId, employee);
    }

    public static Optional<String> findReservationViolation(Employee employee, TimeSlotReservation newReservation) {
        Objects.requireNonNull(employee, "employee must not be null");
        Objects.requireNonNull(newReservation, "reservation must not be null");

        if (employee.getStatus() == Status.TERMINATED) {
            return Optional.of("Employee is terminated");
        }

        if (employee.isTimeSlotReserved(newReservation)) {
            return Optional.of("This time slot is already reserved for this employee");
        }

        if (!requiresMandatoryRest(newReservation.reason())) {
            return Optional.empty();
        }

        Optional<String> violationBefore = validateMandatoryRestBeforeReservation(employee, newReservation);
        if (violationBefore.isPresent()) {
            return violationBefore;
        }

        return validateMandatoryRestAfterReservation(employee, newReservation);
    }

    private static boolean requiresMandatoryRest(Reason reason) {
        return reason == Reason.WORK || reason == Reason.TRAINING;
    }

    private static Optional<TimeSlotReservation> findClosestPreviousReservation(
            Employee employee, TimeSlotReservation newReservation
    ) {
        return employee.getTimeSlotReservations().stream()
                .filter(existing -> !existing.to().isAfter(newReservation.from()))
                .max(Comparator.comparing(TimeSlotReservation::to));
    }

    private static Optional<TimeSlotReservation> findClosestNextReservation(
            Employee employee, TimeSlotReservation newReservation
    ) {
        return employee.getTimeSlotReservations().stream()
                .filter(existing -> !existing.from().isBefore(newReservation.to()))
                .min(Comparator.comparing(TimeSlotReservation::from));
    }

    private static Optional<String> validateMandatoryRestBeforeReservation(Employee employee,
                                                                           TimeSlotReservation newReservation) {
        Optional<TimeSlotReservation> previousOpt = findClosestPreviousReservation(employee, newReservation);

        if (previousOpt.isEmpty()) {
            return Optional.empty();
        }

        TimeSlotReservation previous = previousOpt.get();

        if (!requiresMandatoryRest(previous.reason())) {
            return Optional.empty();
        }

        Duration gap = Duration.between(previous.to(), newReservation.from());
        if (gap.compareTo(MANDATORY_REST_DURATION) < 0) {
            return Optional.of("Employee does not have required mandatory rest before this reservation");
        }

        return Optional.empty();
    }

    private static Optional<String> validateMandatoryRestAfterReservation(Employee employee,
                                                                          TimeSlotReservation newReservation) {
        Optional<TimeSlotReservation> nextOpt = findClosestNextReservation(employee, newReservation);

        if (nextOpt.isEmpty()) {
            return Optional.empty();
        }

        TimeSlotReservation next = nextOpt.get();

        if (!requiresMandatoryRest(next.reason())) {
            return Optional.empty();
        }

        LocalDateTime mandatoryRestEnd = newReservation.to().plus(MANDATORY_REST_DURATION);

        if (mandatoryRestEnd.isAfter(next.from())) {
            return Optional.of("Employee would not have required mandatory rest after this reservation");
        }

        return Optional.empty();
    }

    private void addMandatoryRestReservation(TimeSlotReservation workReservation, Employee employee) {
        LocalDateTime defaultRestEnd = workReservation.to().plus(MANDATORY_REST_DURATION);

        Optional<TimeSlotReservation> nextReservationOpt = employee.getTimeSlotReservations().stream()
                .filter(existing -> !existing.from().isBefore(workReservation.to()))
                .min(Comparator.comparing(TimeSlotReservation::from));

        LocalDateTime actualRestEnd = defaultRestEnd;

        if (nextReservationOpt.isPresent()) {
            TimeSlotReservation nextReservation = nextReservationOpt.get();

            if (nextReservation.from().isBefore(defaultRestEnd) && !requiresMandatoryRest(nextReservation.reason())) {
                actualRestEnd = nextReservation.from();
            }
        }
        if (!workReservation.to().isBefore(actualRestEnd)) {
            return;
        }

        employee.addTimeSlotReservation(new TimeSlotReservation(
                workReservation.to(),
                actualRestEnd,
                Reason.REST
        ));
    }
}
