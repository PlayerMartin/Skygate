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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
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

        List<TimeSlotReservation> mandatoryRestReservations = requiresMandatoryRest(newTimeSlotReservation.reason())
                ? createMandatoryRestReservations(newTimeSlotReservation, employee)
                : List.of();

        employee.addTimeSlotReservation(newTimeSlotReservation);
        mandatoryRestReservations.forEach(employee::addTimeSlotReservation);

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

    private static Optional<String> validateMandatoryRestBeforeReservation(Employee employee,
                                                                           TimeSlotReservation newReservation) {
        Optional<TimeSlotReservation> previousWorkOpt = employee.getTimeSlotReservations().stream()
                .filter(existing -> requiresMandatoryRest(existing.reason()))
                .filter(existing -> !existing.to().isAfter(newReservation.from()))
                .max(Comparator.comparing(TimeSlotReservation::to));

        if (previousWorkOpt.isEmpty()) {
            return Optional.empty();
        }

        TimeSlotReservation previousWork = previousWorkOpt.get();

        Duration gap = Duration.between(previousWork.to(), newReservation.from());
        if (gap.compareTo(MANDATORY_REST_DURATION) < 0) {
            return Optional.of("Employee does not have required mandatory rest before this reservation");
        }

        return Optional.empty();
    }


    private static Optional<String> validateMandatoryRestAfterReservation(Employee employee,
                                                                          TimeSlotReservation newReservation) {
        LocalDateTime mandatoryRestEnd = newReservation.to().plus(MANDATORY_REST_DURATION);

        boolean hasWorkDuringMandatoryRest = employee.getTimeSlotReservations().stream()
                .filter(existing -> !existing.from().isBefore(newReservation.to()))
                .filter(existing -> existing.from().isBefore(mandatoryRestEnd))
                .anyMatch(existing -> requiresMandatoryRest(existing.reason()));

        if (hasWorkDuringMandatoryRest) {
            return Optional.of("Employee would not have required mandatory rest after this reservation");
        }

        return Optional.empty();
    }

    private static List<TimeSlotReservation> createMandatoryRestReservations(
            TimeSlotReservation workReservation,
            Employee employee
    ) {
        LocalDateTime mandatoryRestStart = workReservation.to();
        LocalDateTime mandatoryRestEnd = mandatoryRestStart.plus(MANDATORY_REST_DURATION);
        LocalDateTime current = mandatoryRestStart;

        List<TimeSlotReservation> restReservations = new ArrayList<>();

        List<TimeSlotReservation> reservationsDuringRest = employee.getTimeSlotReservations().stream()
                .filter(existing -> existing.to().isAfter(mandatoryRestStart))
                .filter(existing -> existing.from().isBefore(mandatoryRestEnd))
                .sorted(Comparator.comparing(TimeSlotReservation::from))
                .toList();

        for (TimeSlotReservation existing : reservationsDuringRest) {
            if (requiresMandatoryRest(existing.reason())) {
                throw new ReservationException("Employee would not have required mandatory rest after this reservation");
            }

            if (current.isBefore(existing.from())) {
                restReservations.add(new TimeSlotReservation(
                        current,
                        existing.from(),
                        Reason.REST
                ));
            }

            if (current.isBefore(existing.to())) {
                current = existing.to();
            }
        }

        if (current.isBefore(mandatoryRestEnd)) {
            restReservations.add(new TimeSlotReservation(
                    current,
                    mandatoryRestEnd,
                    Reason.REST
            ));
        }

        return restReservations;
    }
}
