package cz.muni.fi.pa165.flightservice.domain.model;


import lombok.Getter;

import java.util.Objects;

@Getter
public class Employee {
    private final int id;
    private final String firstName;
    private final String lastName;
    private final Role role;

    public Employee(int id, String firstName, String lastName, Role role) {
        Objects.requireNonNull(id, "Employee ID is required");
        Objects.requireNonNull(role, "Role is required");
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Employee)) return false;
        return id == ((Employee) o).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "Employee[" + id + " " + role + "]";
    }

    public enum Role {
        PILOT,
        CO_PILOT,
        FLIGHT_ATTENDANT,
        GROUND_CREW,
    }
}