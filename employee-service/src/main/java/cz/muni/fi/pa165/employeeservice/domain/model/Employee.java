package cz.muni.fi.pa165.employeeservice.domain.model;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Role;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 *
 * @author Vladimir Borek
 */
public class Employee {
    private final Integer id;
    private final String firstName;
    private final String lastName;
    private final List<TimeSlot> timeSlots = new ArrayList<>();
    private final Set<Qualification> qualifications = new HashSet<>();
    private final Set<Language> languages = new HashSet<>();
    private Status status;
    private Role role;

    public Employee(Integer id, String firstName, String lastName, Status status, Role role) {
        this.id = requirePositive(id, "id");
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

    private static int requirePositive(int value, String fieldName) {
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
        this.status = status;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public List<TimeSlot> getUnavailabilitySlots() {
        return List.copyOf(timeSlots);
    }

    public void addUnavailabilitySlot(TimeSlot timeSlot) {
        if (!checkTimeSlotOverlap(timeSlot)) {
            throw new IllegalArgumentException("TimeSlot overlap for this employee");
        }
        timeSlots.add(Objects.requireNonNull(timeSlot, "unavailabilitySlot must not be null"));
    }

    public void removeUnavailabilitySlot(TimeSlot timeSlot) {
        Objects.requireNonNull(timeSlot, "unavailabilitySlot must not be null");
        timeSlots.remove(timeSlot);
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

    private boolean checkTimeSlotOverlap(TimeSlot timeSlot) {
        return timeSlots.stream().noneMatch(slot -> slot.overlaps(timeSlot.from(), timeSlot.to()));
    }
}
