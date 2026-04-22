package cz.muni.fi.pa165.employeeservice.application.service;

import cz.muni.fi.pa165.employeeservice.application.exceptions.EmployeeNotFoundException;
import cz.muni.fi.pa165.employeeservice.application.service.model.Crew;
import cz.muni.fi.pa165.employeeservice.application.service.model.CrewRequirements;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlotReservation;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.employeeservice.domain.repository.EmployeeRepository;
import cz.muni.fi.pa165.shared.enums.employee.Role;
import org.springframework.stereotype.Service;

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

    public boolean isEmployeeAvailableInTimeSlot(Integer employeeId, TimeSlotReservation timeSlotReservation) {
        Objects.requireNonNull(employeeId, "employee must not be null");
        Objects.requireNonNull(timeSlotReservation, "timeSlot must not be null");

        Employee employee = employeeRepository.getById(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId));

        if (employee.getStatus() == Status.TERMINATED) {
            return false;
        }

        return employee.isTimeSlotFree(timeSlotReservation);
    }

    private boolean isEligibleEmployee(Employee employee, Role requiredRole,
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

    public Crew findEligibleCrewMembers(CrewRequirements crewRequirements) {
        Objects.requireNonNull(crewRequirements, "crewRequirements must not be null");

        List<Employee> pilots = findEligibleRoleEmployees(crewRequirements.timeSlotReservation(), Role.PILOT,
                crewRequirements.pilotQualifications(), crewRequirements.crewLanguages());
        List<Employee> flightAttendants = findEligibleRoleEmployees(crewRequirements.timeSlotReservation(), Role.FLIGHT_ATTENDANT,
                crewRequirements.flightAttendantQualifications(), crewRequirements.crewLanguages());

        return new Crew(pilots, flightAttendants);
    }

    private List<Employee> findEligibleRoleEmployees(TimeSlotReservation timeSlotReservation, Role role,
                                                     Set<Qualification> qualifications, Set<Language> crewLanguages) {
        return employeeRepository.getAll().stream()
                .filter(employee -> isEmployeeAvailableInTimeSlot(employee.getId(), timeSlotReservation))
                .filter(employee -> isEligibleEmployee(employee, role, qualifications, crewLanguages))
                .sorted(Comparator.comparing(Employee::getLastName)
                        .thenComparing(Employee::getFirstName)
                        .thenComparing(Employee::getId))
                .toList();
    }

}
