package cz.muni.fi.pa165.employeeservice.domain.repository;

import cz.muni.fi.pa165.employeeservice.domain.model.Employee;

import java.util.List;

/**
 *
 * @author Vladimir Borek
 */
public interface EmployeeRepository {

	Employee getById(int id);

	List<Employee> getAll();

	Employee create(Employee employee);

	Employee update(int id, Employee employee);

	void delete(int id);
	// TODO: potentially rework int to uuid in whole project for security reasons
}
