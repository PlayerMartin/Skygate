package cz.muni.fi.pa165.employeeservice.presentation;

import cz.muni.fi.pa165.employeeservice.application.dto.AvailabilityCheckDto;
import cz.muni.fi.pa165.employeeservice.application.dto.CrewDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeDetailDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeSummaryDto;
import cz.muni.fi.pa165.employeeservice.application.facade.EmployeeFacade;
import cz.muni.fi.pa165.employeeservice.config.SecurityConfig;
import cz.muni.fi.pa165.employeeservice.presentation.exceptions.ApiError;
import cz.muni.fi.pa165.employeeservice.presentation.requests.CrewRequirementsRequest;
import cz.muni.fi.pa165.employeeservice.presentation.requests.EmployeeRequest;
import cz.muni.fi.pa165.employeeservice.presentation.requests.TimeSlotReservationRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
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

@Tag(
        name = "Employees",
        description = "Operations for employee management, crew planning, availability checks, and time reservations"
)
@Validated
@RestController
@RequestMapping("/api/employees")
@SecurityRequirement(name = SecurityConfig.SECURITY_SCHEME_NAME)
public class EmployeeController {

    private final EmployeeFacade employeeFacade;

    public EmployeeController(EmployeeFacade employeeFacade) {
        this.employeeFacade = employeeFacade;
    }

    @Operation(
            summary = "Get all employees",
            description = "Returns all employees currently stored in the employee service."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Employees retrieved successfully",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = EmployeeSummaryDto.class)))
    )
    @GetMapping
    public List<EmployeeSummaryDto> getAllEmployees() {
        return employeeFacade.getAllEmployees();
    }

    @Operation(
            summary = "Get employee by ID",
            description = "Returns detailed information about a single employee."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Employee found",
            content = @Content(schema = @Schema(implementation = EmployeeDetailDto.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Employee does not exist",
            content = @Content(schema = @Schema(implementation = ApiError.class))
    )

    @GetMapping("/{id}")
    public EmployeeDetailDto getEmployeeById(@PathVariable int id) {
        return employeeFacade.getEmployeeById(id);
    }

    @Operation(
            summary = "Create employee",
            description = "Creates a new employee from the provided request payload."
    )
    @ApiResponse(
            responseCode = "201",
            description = "Employee created successfully",
            content = @Content(schema = @Schema(implementation = EmployeeDetailDto.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Invalid request payload",
            content = @Content(schema = @Schema(implementation = ApiError.class))
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeDetailDto createEmployee(@Valid @RequestBody EmployeeRequest request) {
        return employeeFacade.createEmployee(RequestMapper.toEmployeeUserInputDto(request));
    }

    @Operation(
            summary = "Delete employee",
            description = "Deletes an employee by ID."
    )

    @ApiResponse(responseCode = "204", description = "Employee deleted successfully")
    @ApiResponse(
            responseCode = "404",
            description = "Employee does not exist",
            content = @Content(schema = @Schema(implementation = ApiError.class))
    )
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployee(@PathVariable int id) {
        employeeFacade.deleteEmployee(id);
    }

    @Operation(
            summary = "Update employee",
            description = "Updates the basic information, languages, and qualifications of an employee."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Employee updated successfully",
            content = @Content(schema = @Schema(implementation = EmployeeDetailDto.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Invalid request payload",
            content = @Content(schema = @Schema(implementation = ApiError.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Employee does not exist",
            content = @Content(schema = @Schema(implementation = ApiError.class))
    )
    @PutMapping("/{id}")
    public EmployeeDetailDto updateEmployee(@Valid @RequestBody EmployeeRequest request, @PathVariable int id) {
        return employeeFacade.updateEmployee(id, RequestMapper.toEmployeeUserInputDto(request));
    }

    @Operation(
            summary = "Find eligible crew members",
            description = "Returns pilots and flight attendants that satisfy requested qualifications, languages, and availability."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Crew eligibility evaluated successfully",
            content = @Content(schema = @Schema(implementation = CrewDto.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Invalid crew requirements",
            content = @Content(schema = @Schema(implementation = ApiError.class))
    )
    @PostMapping("/eligible-crew-members")
    public CrewDto findEligibleCrewMembers(@Valid @RequestBody CrewRequirementsRequest request) {
        return employeeFacade.findEligibleCrewMembers(RequestMapper.toCrewRequirementsDto(request));
    }

    @Operation(
            summary = "Check employee availability",
            description = "Checks whether a given employee is available for the requested time slot."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Availability checked successfully",
            content = @Content(schema = @Schema(implementation = AvailabilityCheckDto.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Invalid reservation request",
            content = @Content(schema = @Schema(implementation = ApiError.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Employee does not exist",
            content = @Content(schema = @Schema(implementation = ApiError.class))
    )
    @PostMapping("/{id}/availability")
    public AvailabilityCheckDto checkAvailability(@PathVariable int id, @Valid @RequestBody TimeSlotReservationRequest request) {
        return employeeFacade.checkAvailability(id, RequestMapper.toTimeSlotDto(request)
        );
    }

    @Operation(
            summary = "Add time reservation",
            description = "Adds a reservation for an employee. Work or training reservations may trigger mandatory rest reservations automatically."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Reservation added successfully",
            content = @Content(schema = @Schema(implementation = EmployeeDetailDto.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Reservation violates validation or business rules",
            content = @Content(schema = @Schema(implementation = ApiError.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Employee does not exist",
            content = @Content(schema = @Schema(implementation = ApiError.class))
    )
    @PostMapping("/{id}/time-reservation")
    public EmployeeDetailDto addTimeReservation(@PathVariable int id, @Valid @RequestBody TimeSlotReservationRequest request) {
        return employeeFacade.addTimeReservation(id, RequestMapper.toTimeSlotDto(request));
    }
}
