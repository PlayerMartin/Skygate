package cz.muni.fi.pa165.employeeservice;

import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlotReservation;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Reason;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.employeeservice.domain.repository.EmployeeRepository;
import cz.muni.fi.pa165.employeeservice.infrastructure.persistence.EmployeeJpaRepository;
import cz.muni.fi.pa165.shared.enums.employee.Role;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {"spring.jms.listener.auto-startup=false"})
@Transactional
@ActiveProfiles("test")
class EmployeeJpaRepositoryTest {

    @Autowired
    private EmployeeJpaRepository employeeJpaRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @PersistenceContext
    private EntityManager em;

    @BeforeEach
    void setUp() {
        employeeJpaRepository.deleteAll();
        em.flush();
    }

    private Employee buildEmployee(String firstName, String lastName, Status status, Role role) {
        Employee employee = new Employee(firstName, lastName, status, role);
        employee.addQualification(Qualification.SAFETY_TRAINING);
        employee.addLanguage(Language.ENGLISH);
        return employee;
    }

    @Test
    void findAllByOrderByIdAsc_returnsEmployeesOrderedById() {
        Employee first = employeeJpaRepository.save(buildEmployee("John", "Alpha", Status.ACTIVE, Role.PILOT));
        Employee second = employeeJpaRepository.save(buildEmployee("Alice", "Bravo", Status.ACTIVE, Role.FLIGHT_ATTENDANT));
        em.flush();
        em.clear();

        List<Employee> result = employeeJpaRepository.findAllByOrderByIdAsc();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo(first.getId());
        assertThat(result.get(1).getId()).isEqualTo(second.getId());
    }

    @Test
    void getById_returnsPersistedEmployee() {
        Employee persisted = employeeRepository.create(buildEmployee("John", "Doe", Status.ACTIVE, Role.PILOT));
        em.flush();
        em.clear();

        Optional<Employee> result = employeeRepository.getById(persisted.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getFirstName()).isEqualTo("John");
        assertThat(result.get().getQualifications()).containsExactly(Qualification.SAFETY_TRAINING);
    }

    @Test
    void getAll_returnsEmployeesOrderedById() {
        Employee first = employeeRepository.create(buildEmployee("John", "Alpha", Status.ACTIVE, Role.PILOT));
        Employee second = employeeRepository.create(buildEmployee("Alice", "Bravo", Status.ACTIVE, Role.FLIGHT_ATTENDANT));
        em.flush();
        em.clear();

        List<Employee> result = employeeRepository.getAll();

        assertThat(result).extracting(Employee::getId).containsExactly(first.getId(), second.getId());
    }

    @Test
    void create_persistsEmployeeWithCollections() {
        Employee employee = buildEmployee("Maria", "Sky", Status.ACTIVE, Role.PILOT);
        employee.addQualification(Qualification.CPR_CERTIFICATION);
        employee.addTimeSlotReservation(new TimeSlotReservation(
                LocalDateTime.of(2026, 5, 1, 8, 0),
                LocalDateTime.of(2026, 5, 1, 12, 0),
                Reason.WORK
        ));

        Employee created = employeeRepository.create(employee);

        assertThat(created.getId()).isNotNull();
        em.flush();
        em.clear();

        Employee persisted = em.find(Employee.class, created.getId());
        assertThat(persisted).isNotNull();
        assertThat(persisted.getQualifications()).contains(Qualification.CPR_CERTIFICATION);
        assertThat(persisted.getTimeSlotReservations()).hasSize(1);
    }

    @Test
    void update_persistsChangedValues() {
        Employee created = employeeRepository.create(buildEmployee("John", "Doe", Status.ACTIVE, Role.PILOT));

        Employee updated = new Employee(created.getId(), "Jane", "Roe", Status.ON_LEAVE, Role.FLIGHT_ATTENDANT);
        updated.addQualification(Qualification.CPR_CERTIFICATION);
        updated.addLanguage(Language.GERMAN);
        updated.addTimeSlotReservation(new TimeSlotReservation(
                LocalDateTime.of(2026, 5, 2, 9, 0),
                LocalDateTime.of(2026, 5, 2, 11, 0),
                Reason.VACATION
        ));

        Employee result = employeeRepository.update(created.getId(), updated);

        assertThat(result.getFirstName()).isEqualTo("Jane");
        em.flush();
        em.clear();

        Employee persisted = em.find(Employee.class, created.getId());
        assertThat(persisted.getLastName()).isEqualTo("Roe");
        assertThat(persisted.getStatus()).isEqualTo(Status.ON_LEAVE);
        assertThat(persisted.getRole()).isEqualTo(Role.FLIGHT_ATTENDANT);
        assertThat(persisted.getLanguages()).containsExactly(Language.GERMAN);
        assertThat(persisted.getTimeSlotReservations()).hasSize(1);
    }

    @Test
    void update_withMismatchedIds_throwsWrappedIllegalArgumentException() {
        Employee created = employeeRepository.create(buildEmployee("John", "Doe", Status.ACTIVE, Role.PILOT));
        Integer employeeId = created.getId();
        Employee mismatched = new Employee(employeeId + 1, "Jane", "Roe", Status.ACTIVE, Role.PILOT);

        assertThatThrownBy(() -> employeeRepository.update(employeeId, mismatched))
                .isInstanceOf(InvalidDataAccessApiUsageException.class)
                .hasRootCauseInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Employee id in path and payload must match");
    }


    @Test
    void delete_existingEmployee_returnsTrueAndRemovesEmployee() {
        Employee created = employeeRepository.create(buildEmployee("John", "Doe", Status.ACTIVE, Role.PILOT));

        boolean deleted = employeeRepository.delete(created.getId());

        assertThat(deleted).isTrue();
        em.flush();
        assertThat(employeeJpaRepository.findById(created.getId())).isEmpty();
    }

    @Test
    void delete_nonExistingEmployee_returnsFalse() {
        assertThat(employeeRepository.delete(999999)).isFalse();
    }
}
