package cz.muni.fi.pa165.employeeservice.repository;

import cz.muni.fi.pa165.employeeservice.application.messaging.EmployeeEventPublisher;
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
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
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

    @MockitoBean
    private JwtDecoder jwtDecoder;
    @MockitoBean
    private EmployeeEventPublisher employeeEventPublisher;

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

    @Test
    void getById_nonExistingEmployee_returnsEmpty() {
        Optional<Employee> result = employeeRepository.getById(999999);

        assertThat(result).isEmpty();
    }

    @Test
    void create_persistsMultipleLanguagesAndQualifications() {
        Employee employee = buildEmployee("Eva", "Stone", Status.ACTIVE, Role.FLIGHT_ATTENDANT);
        employee.addQualification(Qualification.CPR_CERTIFICATION);
        employee.addLanguage(Language.GERMAN);

        Employee created = employeeRepository.create(employee);

        em.flush();
        em.clear();

        Employee persisted = em.find(Employee.class, created.getId());
        assertThat(persisted.getQualifications())
                .containsExactlyInAnyOrder(Qualification.SAFETY_TRAINING, Qualification.CPR_CERTIFICATION);
        assertThat(persisted.getLanguages())
                .containsExactlyInAnyOrder(Language.ENGLISH, Language.GERMAN);
    }

    @Test
    void create_withNullEmployee_throwsNullPointerException() {
        assertThatThrownBy(() -> employeeRepository.create(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("employee must not be null");
    }

    @Test
    void update_withNullEmployee_throwsNullPointerException() {
        Employee created = employeeRepository.create(buildEmployee("John", "Doe", Status.ACTIVE, Role.PILOT));
        Integer employeeId = created.getId();

        assertThatThrownBy(() -> employeeRepository.update(employeeId, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("employee must not be null");
    }

    @Test
    void update_withNullId_throwsNullPointerException() {
        Employee employee = new Employee(1, "John", "Doe", Status.ACTIVE, Role.PILOT);

        assertThatThrownBy(() -> employeeRepository.update(null, employee))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("id must not be null");
    }

    @Test
    void update_withNullPayloadId_throwsInvalidDataAccessApiUsageException() {
        Employee created = employeeRepository.create(buildEmployee("John", "Doe", Status.ACTIVE, Role.PILOT));
        Integer employeeId = created.getId();

        Employee payload = new Employee("Jane", "Roe", Status.ACTIVE, Role.FLIGHT_ATTENDANT);

        assertThatThrownBy(() -> employeeRepository.update(employeeId, payload))
                .isInstanceOf(InvalidDataAccessApiUsageException.class)
                .hasRootCauseInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Employee id in payload must not be null");
    }

    @Test
    void delete_thenGetAll_doesNotContainDeletedEmployee() {
        Employee first = employeeRepository.create(buildEmployee("John", "Doe", Status.ACTIVE, Role.PILOT));
        Employee second = employeeRepository.create(buildEmployee("Alice", "Smith", Status.ACTIVE, Role.FLIGHT_ATTENDANT));

        boolean deleted = employeeRepository.delete(first.getId());

        assertThat(deleted).isTrue();
        em.flush();
        em.clear();

        List<Employee> result = employeeRepository.getAll();
        assertThat(result).extracting(Employee::getId).containsExactly(second.getId());
    }

    @Test
    void delete_withNullId_throwsInvalidDataAccessApiUsageException() {
        assertThatThrownBy(() -> employeeRepository.delete(null))
                .isInstanceOf(InvalidDataAccessApiUsageException.class);
    }

    @Test
    void saveAndLoad_preservesTimeSlotReservations() {
        Employee employee = buildEmployee("Mia", "Taylor", Status.ACTIVE, Role.PILOT);
        employee.addTimeSlotReservation(new TimeSlotReservation(
                LocalDateTime.of(2026, 7, 1, 8, 0),
                LocalDateTime.of(2026, 7, 1, 12, 0),
                Reason.WORK
        ));
        employee.addTimeSlotReservation(new TimeSlotReservation(
                LocalDateTime.of(2026, 7, 2, 8, 0),
                LocalDateTime.of(2026, 7, 2, 10, 0),
                Reason.VACATION
        ));

        Employee created = employeeRepository.create(employee);

        em.flush();
        em.clear();

        Employee persisted = employeeRepository.getById(created.getId()).orElseThrow();
        assertThat(persisted.getTimeSlotReservations()).hasSize(2);
        assertThat(persisted.getTimeSlotReservations())
                .extracting(TimeSlotReservation::reason)
                .containsExactlyInAnyOrder(Reason.WORK, Reason.VACATION);
    }
}
