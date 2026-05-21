package cz.muni.fi.pa165.flightservice.domain.model;


import cz.muni.fi.pa165.shared.enums.employee.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Entity
@Getter
@Setter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@Table(name = "employee")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(lombok.AccessLevel.NONE)
    private int id;

    @Setter(lombok.AccessLevel.NONE)
    @Column(nullable = false, unique = true)
    private int foreignId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    public Employee(int foreignId, Role role) {
        if (foreignId <= 0) {
            throw new IllegalArgumentException("Employee foreignId is required");
        }
        Objects.requireNonNull(role, "Employee role is required");
        this.foreignId = foreignId;
        this.role = role;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Employee)) return false;
        return foreignId == ((Employee) o).foreignId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(foreignId);
    }

    @Override
    public String toString() {
        return "Employee[" + foreignId + " " + role + "]";
    }
}
