package cz.muni.fi.pa165.employeeservice.infrastructure.persistence;

import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 *
 * @author Vladimir Borek
 */
public interface EmployeeJpaRepository extends JpaRepository<Employee, Integer> {
    List<Employee> findAllByOrderByIdAsc();
}