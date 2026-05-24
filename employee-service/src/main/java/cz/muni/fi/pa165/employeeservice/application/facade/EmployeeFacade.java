package cz.muni.fi.pa165.employeeservice.application.facade;

import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeDetailDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeSummaryDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeUserInputDto;
import cz.muni.fi.pa165.employeeservice.application.mapper.EmployeeMapper;
import cz.muni.fi.pa165.employeeservice.application.service.EmployeeService;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 *
 * @author Vladimir Borek
 */
@Component
public class EmployeeFacade {
    private final EmployeeService employeeService;

    public EmployeeFacade(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    public List<EmployeeSummaryDto> getAllEmployees() {
        return employeeService.getAll().stream()
                .map(EmployeeMapper::toEmployeeSummaryDto)
                .toList();
    }

    public EmployeeDetailDto getEmployeeById(int id) {
        return EmployeeMapper.toEmployeeDetailDto(employeeService.getById(id));
    }

    public EmployeeDetailDto createEmployee(EmployeeUserInputDto dto) {
        Employee employee = EmployeeMapper.fromEmployeeUserInputDto(dto);
        return EmployeeMapper.toEmployeeDetailDto(employeeService.create(employee));
    }

    public EmployeeDetailDto updateEmployee(Integer employeeId, EmployeeUserInputDto dto) {
        Employee employee = EmployeeMapper.fromEmployeeUserInputDto(dto);
        return EmployeeMapper.toEmployeeDetailDto(employeeService.update(employeeId, employee));
    }

    public void deleteEmployee(Integer employeeId) {
        employeeService.delete(employeeId);
    }
}
