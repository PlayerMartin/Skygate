package cz.muni.fi.pa165.employeeservice.presentation;

import cz.muni.fi.pa165.employeeservice.application.dto.AvailabilityCheckDto;
import cz.muni.fi.pa165.employeeservice.application.dto.CrewDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeDetailDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeSummaryDto;
import cz.muni.fi.pa165.employeeservice.application.facade.EmployeeFacade;
import cz.muni.fi.pa165.employeeservice.presentation.requests.CrewRequirementsRequest;
import cz.muni.fi.pa165.employeeservice.presentation.requests.EmployeeRequest;
import cz.muni.fi.pa165.employeeservice.presentation.requests.TimeSlotRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
public class EmployeeController {

    private final EmployeeFacade employeeFacade;

    public EmployeeController(EmployeeFacade employeeFacade) {
        this.employeeFacade = employeeFacade;
    }

    @GetMapping
    public List<EmployeeSummaryDto> getAllEmployees() {
        return employeeFacade.getAllEmployees();
    }

    @GetMapping("/{id}")
    public EmployeeDetailDto getEmployeeById(@PathVariable int id) {
        return employeeFacade.getEmployeeById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeDetailDto createEmployee(@Valid @RequestBody EmployeeRequest request) {
        return employeeFacade.createEmployee(RequestMapper.toEmployeeUserInputDto(request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployee(@PathVariable int id) {
        employeeFacade.deleteEmployee(id);
    }

    @PutMapping("/{id}")
    public EmployeeDetailDto updateEmployee(@Valid @RequestBody EmployeeRequest request, @PathVariable int id) {
        return employeeFacade.updateEmployee(id, RequestMapper.toEmployeeUserInputDto(request));
    }

    @PostMapping("/{id}/unavailability-slots")
    public EmployeeDetailDto addUnavailabilitySlot(@PathVariable int id, @Valid @RequestBody TimeSlotRequest request) {
        return employeeFacade.addUnavailabilitySlot(id, RequestMapper.toTimeSlotDto(request));
    }

    @PostMapping("/eligible-crew")
    public CrewDto findEligibleCrew(@Valid @RequestBody CrewRequirementsRequest request) {
        return employeeFacade.findEligibleCrew(RequestMapper.toCrewRequirementsDto(request));
    }

    @PostMapping("/{id}/availability")
    public AvailabilityCheckDto checkAvailability(
            @PathVariable int id,
            @Valid @RequestBody TimeSlotRequest request
    ) {
        return employeeFacade.checkAvailability(
                id,
                RequestMapper.toTimeSlotDto(request)
        );
    }
}
