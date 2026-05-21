package cz.muni.fi.pa165.flightservice.domain.model;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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

    public Employee(int foreignId) {
        if (foreignId <= 0) {
            throw new IllegalArgumentException("Employee foreignId is required");
        }
        this.foreignId = foreignId;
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
        return "Employee[" + foreignId + "]";
    }
}
