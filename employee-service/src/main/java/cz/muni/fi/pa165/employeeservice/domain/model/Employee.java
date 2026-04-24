package cz.muni.fi.pa165.employeeservice.domain.model;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Role;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(
        name = "employees",
        indexes = {
                @Index(name = "idx_employee_last_name_first_name", columnList = "last_name, first_name")
        }
)
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private Status status;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 32)
    private Role role;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "employee_time_slot_reservations",
            joinColumns = @JoinColumn(name = "employee_id"),
            indexes = {
                    @Index(name = "idx_employee_time_slot_employee_start", columnList = "employee_id, starts_at"),
                    @Index(name = "idx_employee_time_slot_employee_end", columnList = "employee_id, ends_at")
            }
    )
    private List<TimeSlotReservation> timeSlotReservations = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER, targetClass = Qualification.class)
    @CollectionTable(
            name = "employee_qualifications",
            joinColumns = @JoinColumn(name = "employee_id"),
            uniqueConstraints = {
                    @UniqueConstraint(name = "uk_employee_qualification", columnNames = {"employee_id", "qualification"})
            }
    )
    @Column(name = "qualification", nullable = false, length = 64)
    @Enumerated(EnumType.STRING)
    private Set<Qualification> qualifications = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER, targetClass = Language.class)
    @CollectionTable(
            name = "employee_languages",
            joinColumns = @JoinColumn(name = "employee_id"),
            uniqueConstraints = {
                    @UniqueConstraint(name = "uk_employee_language", columnNames = {"employee_id", "language"})
            }
    )
    @Column(name = "language", nullable = false, length = 32)
    @Enumerated(EnumType.STRING)
    private Set<Language> languages = new HashSet<>();

    protected Employee() {
    }

    public Employee(Integer id, String firstName, String lastName, Status status, Role role) {
        this.id = requirePositiveIfPresent(id, "id");
        this.firstName = requireText(firstName, "firstName");
        this.lastName = requireText(lastName, "lastName");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.role = Objects.requireNonNull(role, "role must not be null");
    }

    public Employee(String firstName, String lastName, Status status, Role role) {
        this.id = null;
        this.firstName = requireText(firstName, "firstName");
        this.lastName = requireText(lastName, "lastName");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.role = Objects.requireNonNull(role, "role must not be null");
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    private static Integer requirePositiveIfPresent(Integer value, String fieldName) {
        if (value == null) {
            return null;
        }
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }
        return value;
    }

    public Integer getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = Objects.requireNonNull(status, "status must not be null");
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = Objects.requireNonNull(role, "role must not be null");
    }

    public List<TimeSlotReservation> getTimeSlotReservations() {
        return List.copyOf(timeSlotReservations);
    }

    public void addTimeSlotReservation(TimeSlotReservation timeSlotReservation) {
        Objects.requireNonNull(timeSlotReservation, "timeSlotReservation must not be null");
        if (isTimeSlotReserved(timeSlotReservation)) {
            throw new IllegalArgumentException("This TimeSlot is already reserved for this employee");
        }
        timeSlotReservations.add(timeSlotReservation);
    }

    public void removeTimeSlotReservations(TimeSlotReservation timeSlotReservation) {
        Objects.requireNonNull(timeSlotReservation, "timeSlotReservation must not be null");
        timeSlotReservations.remove(timeSlotReservation);
    }

    public Set<Qualification> getQualifications() {
        return Set.copyOf(qualifications);
    }

    public void addQualification(Qualification qualification) {
        qualifications.add(Objects.requireNonNull(qualification, "qualification must not be null"));
    }

    public void removeQualification(Qualification qualification) {
        Objects.requireNonNull(qualification, "qualification must not be null");
        qualifications.remove(qualification);
    }

    public Set<Language> getLanguages() {
        return Set.copyOf(languages);
    }

    public void addLanguage(Language language) {
        languages.add(Objects.requireNonNull(language, "language must not be null"));
    }

    public void removeLanguage(Language language) {
        Objects.requireNonNull(language, "language must not be null");
        languages.remove(language);
    }

    public void replaceQualifications(Set<Qualification> values) {
        qualifications.clear();
        qualifications.addAll(Objects.requireNonNull(values, "qualifications must not be null"));
    }

    public void replaceLanguages(Set<Language> values) {
        languages.clear();
        languages.addAll(Objects.requireNonNull(values, "languages must not be null"));
    }

    public boolean isTimeSlotReserved(TimeSlotReservation timeSlotReservation) {
        return timeSlotReservations.stream().anyMatch(slot -> slot.overlaps(timeSlotReservation));
    }
}
