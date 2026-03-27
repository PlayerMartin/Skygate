package cz.muni.fi.pa165.employeeservice.application.service;

import cz.muni.fi.pa165.employeeservice.application.exceptions.EmployeeNotFoundException;
import cz.muni.fi.pa165.employeeservice.application.service.model.Crew;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Role;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.employeeservice.domain.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 *
 * @author Vladimir Borek
 */
@Service
public class PlanningService {
    private final EmployeeRepository employeeRepository;

    public PlanningService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public boolean isAvailableInInterval(Integer employeeId, LocalDateTime from, LocalDateTime to) {
        Objects.requireNonNull(employeeId, "employee must not be null");
        Objects.requireNonNull(from, "from must not be null");
        Objects.requireNonNull(to, "to must not be null");

        if (!from.isBefore(to)) {
            return false;
        }

        Employee employee = employeeRepository.getById(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId));

        if (employee.getStatus() == Status.TERMINATED) {
            return false;
        }
        return employee.getUnavailabilitySlots().stream()
                .noneMatch(slot -> slot.overlaps(from, to));
    }

    private boolean isEligible(
            Employee employee,
            Role requiredRole,
            Set<Qualification> requiredQualifications,
            Set<Language> requiredLanguages
    ) {
        Objects.requireNonNull(employee, "employee must not be null");
        Objects.requireNonNull(requiredQualifications, "requiredQualifications must not be null");
        Objects.requireNonNull(requiredLanguages, "requiredLanguages must not be null");

        if (employee.getStatus() == Status.TERMINATED) {
            return false;
        }

        if (requiredRole != null && employee.getRole() != requiredRole) {
            return false;
        }

        if (!employee.getQualifications().containsAll(requiredQualifications)) {
            return false;
        }

        return employee.getLanguages().containsAll(requiredLanguages);
    }

    public Crew findEligibleCrew(
            LocalDateTime from,
            LocalDateTime to,
            Set<Qualification> captainQualifications,
            Set<Qualification> copilotQualifications,
            Set<Qualification> flightAttendantQualifications,
            Set<Language> crewLanguages
    ) {
        Objects.requireNonNull(from, "from must not be null");
        Objects.requireNonNull(to, "to must not be null");
        Objects.requireNonNull(captainQualifications, "captainQualifications must not be null");
        Objects.requireNonNull(copilotQualifications, "copilotQualifications must not be null");
        Objects.requireNonNull(flightAttendantQualifications, "flightAttendantQualifications must not be null");
        Objects.requireNonNull(crewLanguages, "crewLanguages must not be null");

        if (!from.isBefore(to)) {
            throw new IllegalArgumentException("from must be before to");
        }

        List<Employee> captains = findEligibleCaptains(from, to, captainQualifications, crewLanguages);
        List<Employee> copilots = findEligibleCopilots(from, to, copilotQualifications, crewLanguages);
        List<Employee> flightAttendants = findEligibleFlightAttendants(from, to, flightAttendantQualifications, crewLanguages);

        return new Crew(captains, copilots, flightAttendants,
                captainQualifications, copilotQualifications, flightAttendantQualifications, crewLanguages);
    }

    private List<Employee> findEligibleCaptains(LocalDateTime from,
                                                LocalDateTime to,
                                                Set<Qualification> captainQualifications,
                                                Set<Language> crewLanguages) {
        return employeeRepository.getAll().stream()
                .filter(employee -> isAvailableInInterval(employee.getId(), from, to))
                .filter(employee -> isEligible(employee, Role.CAPTAIN, captainQualifications, crewLanguages))
                .sorted(Comparator.comparing(Employee::getLastName)
                        .thenComparing(Employee::getFirstName)
                        .thenComparing(Employee::getId))
                .toList();
    }

    private List<Employee> findEligibleCopilots(LocalDateTime from,
                                                LocalDateTime to,
                                                Set<Qualification> copilotQualifications,
                                                Set<Language> crewLanguages) {
        return employeeRepository.getAll().stream()
                .filter(employee -> isAvailableInInterval(employee.getId(), from, to))
                .filter(employee -> isEligible(employee, Role.COPILOT, copilotQualifications, crewLanguages))
                .sorted(Comparator.comparing(Employee::getLastName)
                        .thenComparing(Employee::getFirstName)
                        .thenComparing(Employee::getId))
                .toList();
    }

    private List<Employee> findEligibleFlightAttendants(LocalDateTime from,
                                                        LocalDateTime to,
                                                        Set<Qualification> flightAttendantsQualifications,
                                                        Set<Language> crewLanguages) {
        return employeeRepository.getAll().stream()
                .filter(employee -> isAvailableInInterval(employee.getId(), from, to))
                .filter(employee -> isEligible(employee, Role.FLIGHT_ATTENDANT, flightAttendantsQualifications, crewLanguages))
                .sorted(Comparator.comparing(Employee::getLastName)
                        .thenComparing(Employee::getFirstName)
                        .thenComparing(Employee::getId))
                .toList();
    }
}
