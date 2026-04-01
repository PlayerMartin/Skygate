package cz.muni.fi.pa165.employeeservice.application.service;

import cz.muni.fi.pa165.employeeservice.application.exceptions.EmployeeNotFoundException;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlotReservation;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Reason;
import cz.muni.fi.pa165.employeeservice.domain.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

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
public class ReservationService {
    private final Duration MANDATORY_REST_DURATION = Duration.ofHours(12);
    private final EmployeeRepository employeeRepository;

    public ReservationService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public Employee addTimeReservation(Integer employeeId, TimeSlotReservation newTimeSlotReservation) {
        Objects.requireNonNull(employeeId, "employeeId must not be null");
        Objects.requireNonNull(newTimeSlotReservation, "newTimeSlotReservation must not be null");

        Employee employee =  employeeRepository.getById(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId));

        if (employee.isTimeSlotReserved(newTimeSlotReservation)) {
            throw new IllegalArgumentException("This TimeSlot is already reserved for this employee");
        }

        if (isWorkRelated(newTimeSlotReservation.reason())) {
            validateMandatoryRestBeforeReservation(employee, newTimeSlotReservation);
            validateMandatoryRestAfterReservation(employee, newTimeSlotReservation);
        }

        employee.addTimeSlotReservation(newTimeSlotReservation);

        if (isWorkRelated(newTimeSlotReservation.reason())){
            addMandatoryRestReservation(newTimeSlotReservation,employee);
        }
        return employeeRepository.update(employeeId, employee);
    }

    private boolean isWorkRelated(Reason reason) {
        return reason == Reason.WORK || reason == Reason.TRAINING;
    }

    private Optional<TimeSlotReservation> findClosestPreviousReservation(
            Employee employee, TimeSlotReservation newReservation
    ) {
        return employee.getTimeSlotReservations().stream()
                .filter(existing -> !existing.to().isAfter(newReservation.from()))
                .max(Comparator.comparing(TimeSlotReservation::to));
    }
    private Optional<TimeSlotReservation> findClosestNextReservation(
            Employee employee, TimeSlotReservation newReservation
    ) {
        return employee.getTimeSlotReservations().stream()
                .filter(existing -> !existing.from().isBefore(newReservation.to()))
                .min(Comparator.comparing(TimeSlotReservation::from));
    }

    private void validateMandatoryRestBeforeReservation(Employee employee, TimeSlotReservation newReservation) {
        Optional<TimeSlotReservation> previousOpt = findClosestPreviousReservation(employee, newReservation);

        if (previousOpt.isEmpty()) {
            return;
        }

        TimeSlotReservation previous = previousOpt.get();

        if (!isWorkRelated(previous.reason())) {
            return;
        }

        Duration gap = Duration.between(previous.to(), newReservation.from());
        if (gap.compareTo(MANDATORY_REST_DURATION) < 0) {
            throw new IllegalArgumentException(
                    "Employee does not have required mandatory rest before this reservation"
            );
        }
    }

    private void validateMandatoryRestAfterReservation(Employee employee, TimeSlotReservation newReservation) {
        Optional<TimeSlotReservation> nextOpt = findClosestNextReservation(employee, newReservation);

        if (nextOpt.isEmpty()) {
            return;
        }

        TimeSlotReservation next = nextOpt.get();

        if (!isWorkRelated(next.reason())) {
            return;
        }

        LocalDateTime mandatoryRestEnd = newReservation.to().plus(MANDATORY_REST_DURATION);

        if (mandatoryRestEnd.isAfter(next.from())) {
            throw new IllegalArgumentException(
                    "Employee would not have required mandatory rest after this reservation"
            );
        }
    }

    private void addMandatoryRestReservation(TimeSlotReservation workReservation, Employee employee) {
        LocalDateTime defaultRestEnd = workReservation.to().plus(MANDATORY_REST_DURATION);

        Optional<TimeSlotReservation> nextReservationOpt = employee.getTimeSlotReservations().stream()
                .filter(existing -> !existing.from().isBefore(workReservation.to()))
                .min(Comparator.comparing(TimeSlotReservation::from));

        LocalDateTime actualRestEnd = defaultRestEnd;

        if (nextReservationOpt.isPresent()) {
            TimeSlotReservation nextReservation = nextReservationOpt.get();

            if (nextReservation.from().isBefore(defaultRestEnd) && !isWorkRelated(nextReservation.reason())) {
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
