package cz.muni.fi.pa165.employeeservice.infrastructure.persistence;

import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlot;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Role;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.employeeservice.domain.repository.EmployeeRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 *
 * @author Vladimir Borek
 */
@Repository
public class InMemoryEmployeeRepository implements EmployeeRepository {
    private final ConcurrentHashMap<Integer, Employee> employees = new ConcurrentHashMap<>();
    private final AtomicInteger nextId = new AtomicInteger();

    public InMemoryEmployeeRepository() {
        seed();
    }

    private static Employee employeeWithId(Employee employee, Integer id) {
        var employeeWithId = new Employee(
                id,
                employee.getFirstName(),
                employee.getLastName(),
                employee.getStatus(),
                employee.getRole());

        employee.getQualifications().forEach(employeeWithId::addQualification);
        employee.getLanguages().forEach(employeeWithId::addLanguage);
        employee.getUnavailabilitySlots().forEach(employeeWithId::addUnavailabilitySlot);

        return employeeWithId;
    }

    @Override
    public Optional<Employee> getById(Integer id) {
        return Optional.ofNullable(employees.get(id));
    }

    @Override
    public List<Employee> getAll() {
        return employees.values().stream()
                .sorted(Comparator.comparing(Employee::getId))
                .toList();
    }

    @Override
    public Employee create(Employee employee) {
        Employee employeeToStore = employee.getId() == null
                ? employeeWithId(employee, nextId.incrementAndGet())
                : employee;

        Employee previous = employees.putIfAbsent(employeeToStore.getId(), employeeToStore);

        if (previous != null) {
            throw new IllegalArgumentException("Employee with id " + employeeToStore.getId() + " already exists");
        }

        nextId.updateAndGet(current -> Math.max(current, employeeToStore.getId()));
        return employeeToStore;
    }

    @Override
    public Employee update(Integer id, Employee employee) {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(employee, "employee must not be null");

        Employee employeeToStore = employeeWithId(employee, id);
        employees.put(id, employeeToStore);
        return employeeToStore;
    }

    @Override
    public boolean delete(Integer id) {
        return employees.remove(id) != null;
    }

    private void seed() {
        Employee employee1 = new Employee(1, "Charlie", "Kirk", Status.ACTIVE, Role.CAPTAIN);
        employee1.addQualification(Qualification.SAFETY_TRAINING);
        employee1.addQualification(Qualification.FIRST_AID_CERTIFICATION);
        employee1.addLanguage(Language.ENGLISH);
        employee1.addLanguage(Language.CZECH);
        employee1.addUnavailabilitySlot(new TimeSlot(
                LocalDateTime.of(2026, 3, 28, 8, 0),
                LocalDateTime.of(2026, 3, 28, 20, 0)));


        Employee employee2 = new Employee(2, "Peter", "Svoboda", Status.ACTIVE, Role.COPILOT);
        employee2.addQualification(Qualification.SAFETY_TRAINING);
        employee2.addQualification(Qualification.CPR_CERTIFICATION);
        employee2.addLanguage(Language.ENGLISH);
        employee2.addLanguage(Language.SLOVAK);
        employee2.addUnavailabilitySlot(new TimeSlot(
                LocalDateTime.of(2026, 3, 29, 6, 0),
                LocalDateTime.of(2026, 3, 29, 18, 0)));


        Employee employee3 = new Employee(3, "Lucia", "Kovacova", Status.ON_LEAVE, Role.FLIGHT_ATTENDANT);
        employee3.addQualification(Qualification.FIRST_AID_CERTIFICATION);
        employee3.addQualification(Qualification.EMERGENCY_EVACUATION_TRAINING);
        employee3.addLanguage(Language.ENGLISH);
        employee3.addLanguage(Language.GERMAN);
        employee3.addUnavailabilitySlot(new TimeSlot(
                LocalDateTime.of(2026, 3, 27, 0, 0),
                LocalDateTime.of(2026, 4, 3, 23, 59)));


        Employee employee4 = new Employee(4, "Martin", "Hruby", Status.ACTIVE, Role.FLIGHT_ATTENDANT);
        employee4.addQualification(Qualification.DANGEROUS_GOODS_HANDLING);
        employee4.addQualification(Qualification.PASSENGER_SERVICE_TRAINING);
        employee4.addLanguage(Language.ENGLISH);
        employee4.addLanguage(Language.CZECH);
        employee4.addUnavailabilitySlot(new TimeSlot(
                LocalDateTime.of(2026, 3, 30, 12, 0),
                LocalDateTime.of(2026, 3, 31, 12, 0)));


        List<Employee> seedEmployees = List.of(
                employee1,
                employee2,
                employee3,
                employee4
        );

        for (Employee employee : seedEmployees) {
            employees.put(employee.getId(), employee);
        }

        nextId.set(seedEmployees.stream()
                .map(Employee::getId)
                .max(Integer::compareTo)
                .orElse(0));
    }
}
