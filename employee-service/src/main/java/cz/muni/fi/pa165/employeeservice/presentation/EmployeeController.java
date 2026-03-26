package cz.muni.fi.pa165.employeeservice.presentation;

import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeDetailDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeSummaryDto;
import cz.muni.fi.pa165.employeeservice.application.facade.EmployeeFacade;
import cz.muni.fi.pa165.employeeservice.presentation.requests.EmployeeRequest;
import cz.muni.fi.pa165.employeeservice.presentation.requests.RequestMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 *
 * @author Vladimir Borek
 */
@RestController
@RequestMapping("api/employees")
public class EmployeeControler {
	private final EmployeeFacade employeeFacade;
	public EmployeeControler(EmployeeFacade employeeFacade) {
		this.employeeFacade = employeeFacade;
	}
	@GetMapping
	public List<EmployeeSummaryDto> getAllEmployees(){
		return employeeFacade.getAllEmployees();
	}
	@GetMapping("/{id}")
	public EmployeeDetailDto getEmployee(@PathVariable int id){
		return employeeFacade.getEmployeeById(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public EmployeeDetailDto createEmployee(@Valid @RequestBody EmployeeRequest request) {
		return employeeFacade.createEmployee(
				RequestMapper.toEmployeeUserInputDto(request)
		);
	}


}
