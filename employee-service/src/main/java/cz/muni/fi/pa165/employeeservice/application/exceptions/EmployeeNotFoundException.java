package cz.muni.fi.pa165.employeeservice.application.exceptions;

/**
 *
 * @author Vladimir Borek
 */
public class EmployeeNotFoundException extends RuntimeException {
    public EmployeeNotFoundException(Integer employeeId) {
        super("Employee with id " + employeeId + " does not exist");
    }
}
