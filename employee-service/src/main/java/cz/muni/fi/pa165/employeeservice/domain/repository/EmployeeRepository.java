package cz.muni.fi.pa165.employeeservice.domain.repository;

import cz.muni.fi.pa165.employeeservice.domain.model.Employee;

import java.util.List;
import java.util.Optional;

/**
 *
 * @author Vladimir Borek
 */
public interface EmployeeRepository {

	Optional<Employee> getById(Integer id);

	List<Employee> getAll();

	Employee create(Employee employee);

	Employee update(Integer id, Employee employee);

	boolean  delete(Integer id);
	// TODO: potentially rework int to uuid in whole project for security reasons
}
