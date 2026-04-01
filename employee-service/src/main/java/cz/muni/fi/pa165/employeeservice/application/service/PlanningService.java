package cz.muni.fi.pa165.employeeservice.application.service;

import cz.muni.fi.pa165.employeeservice.application.exceptions.EmployeeNotFoundException;
import cz.muni.fi.pa165.employeeservice.application.service.model.Crew;
import cz.muni.fi.pa165.employeeservice.application.service.model.CrewRequirements;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlot;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.employeeservice.domain.repository.EmployeeRepository;
import cz.muni.fi.pa165.shared.enums.employee.Role;
import org.springframework.stereotype.Service;

import java.sql.Time;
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

    public boolean isAvailableInInterval(Integer employeeId, TimeSlot timeSlot) {
        Objects.requireNonNull(employeeId, "employee must not be null");
        Objects.requireNonNull(timeSlot, "timeSlot must not be null");

        Employee employee = employeeRepository.getById(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId));

        if (employee.getStatus() == Status.TERMINATED) {
            return false;
        }
        return employee.getUnavailabilitySlots().stream()
                .noneMatch(slot -> slot.overlaps(timeSlot.from(), timeSlot.to()));
    }
    private boolean isEligibleEmployee( Employee employee, Role requiredRole,
            Set<Qualification> requiredQualifications, Set<Language> requiredLanguages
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

    public Crew findEligibleCrew(CrewRequirements crewRequirements) {
        Objects.requireNonNull(crewRequirements, "crewRequirements must not be null");

        List<Employee> pilots = findEligibleRoleEmployees(crewRequirements.timeSlot(), Role.PILOT,
                crewRequirements.pilotQualifications(), crewRequirements.crewLanguages());
        List<Employee> flightAttendants = findEligibleRoleEmployees(crewRequirements.timeSlot(),Role.FLIGHT_ATTENDANT,
                crewRequirements.pilotQualifications(), crewRequirements.crewLanguages());

        return new Crew(pilots, flightAttendants);
    }

    private List<Employee> findEligibleRoleEmployees(TimeSlot timeSlot, Role role,
                                                     Set<Qualification> qualifications, Set<Language> crewLanguages) {
        return employeeRepository.getAll().stream()
                .filter(employee -> isAvailableInInterval(employee.getId(), timeSlot))
                .filter(employee -> isEligibleEmployee(employee, role, qualifications, crewLanguages))
                .sorted(Comparator.comparing(Employee::getLastName)
                        .thenComparing(Employee::getFirstName)
                        .thenComparing(Employee::getId))
                .toList();
    }

}
