package cz.muni.fi.pa165.employeeservice.domain.model;

import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.shared.enums.employee.Role;

import java.util.*;

/**
 *
 * @author Vladimir Borek
 */
public class Employee {
    private final Integer id;
    private final String firstName;
    private final String lastName;
    private final List<TimeSlotReservation> timeSlotReservations = new ArrayList<>();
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

    public List<TimeSlotReservation> getTimeSlotReservations() {
        return List.copyOf(timeSlotReservations);
    }

    public void addTimeSlotReservation(TimeSlotReservation timeSlotReservation) {
        if (isTimeSlotReserved(timeSlotReservation)) {
            throw new IllegalArgumentException("This TimeSlot is already reserved for this employee");
        }
        timeSlotReservations.add(Objects.requireNonNull(timeSlotReservation, "unavailabilitySlot must not be null"));
    }

    public void removeTimeSlotReservations(TimeSlotReservation timeSlotReservation) {
        Objects.requireNonNull(timeSlotReservation, "unavailabilitySlot must not be null");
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
        return timeSlotReservations.stream().noneMatch(slot -> slot.overlaps(timeSlotReservation));
    }
}
