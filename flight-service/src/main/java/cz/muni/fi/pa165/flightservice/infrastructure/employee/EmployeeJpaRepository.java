package cz.muni.fi.pa165.flightservice.infrastructure.employee;

import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeJpaRepository extends JpaRepository<Employee, Integer> {
    Optional<Employee> findByForeignId(int foreignId);

    default List<Employee> get() {
        return findAll();
    }

    default Optional<Employee> getByForeignId(int id) {
        return findByForeignId(id);
    }

    default Employee create(Employee employee) {
        return save(employee);
    }

    default Employee update(Employee employee) {
        if (!existsById(employee.getId())) {
            throw new EntityNotFoundException("Employee not found with id: " + employee.getId());
        }
        return save(employee);
    }

    default boolean delete(int id) {
        if (!existsById(id)) {
            return false;
        }
        deleteById(id);
        return true;
    }
}
