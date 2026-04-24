package cz.muni.fi.pa165.employeeservice.application.facade;

import cz.muni.fi.pa165.employeeservice.application.dto.AvailabilityCheckDto;
import cz.muni.fi.pa165.employeeservice.application.dto.CrewDto;
import cz.muni.fi.pa165.employeeservice.application.dto.CrewRequirementsDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeDetailDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeSummaryDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeUserInputDto;
import cz.muni.fi.pa165.employeeservice.application.dto.TimeSlotReservationDto;
import cz.muni.fi.pa165.employeeservice.application.mapper.AvailabilityCheckMapper;
import cz.muni.fi.pa165.employeeservice.application.mapper.CrewMapper;
import cz.muni.fi.pa165.employeeservice.application.mapper.EmployeeMapper;
import cz.muni.fi.pa165.employeeservice.application.mapper.TimeSlotReservationMapper;
import cz.muni.fi.pa165.employeeservice.application.service.CrewPlanningService;
import cz.muni.fi.pa165.employeeservice.application.service.EmployeeService;
import cz.muni.fi.pa165.employeeservice.application.service.ReservationService;
import cz.muni.fi.pa165.employeeservice.application.service.model.AvailabilityCheck;
import cz.muni.fi.pa165.employeeservice.application.service.model.Crew;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlotReservation;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 *
 * @author Vladimir Borek
 */
@Component
public class EmployeeFacade {
    private final EmployeeService employeeService;
    private final CrewPlanningService crewPlanningService;
    private final ReservationService reservationService;

    public EmployeeFacade(EmployeeService employeeService, CrewPlanningService crewPlanningService, ReservationService reservationService) {
        this.employeeService = employeeService;
        this.crewPlanningService = crewPlanningService;
        this.reservationService = reservationService;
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

    public CrewDto findEligibleCrewMembers(CrewRequirementsDto requirementsDto) {
        Crew crew = crewPlanningService.findEligibleCrewMembers(CrewMapper.toCrewRequirements(requirementsDto));
        return CrewMapper.toCrewDto(crew);
    }

    public AvailabilityCheckDto checkAvailability(Integer employeeId, TimeSlotReservationDto dto) {
        AvailabilityCheck availabilityCheck = employeeService.checkEmployeeAvailability(employeeId,
                TimeSlotReservationMapper.fromReservationDto(dto));
        return AvailabilityCheckMapper.toAvailabilityCheckDto(availabilityCheck);
    }

    public EmployeeDetailDto addTimeReservation(Integer employeeId, TimeSlotReservationDto reservationDto) {
        TimeSlotReservation reservation = TimeSlotReservationMapper.fromReservationDto(reservationDto);
        Employee updatedEmployee = reservationService.addTimeReservation(employeeId, reservation);
        return EmployeeMapper.toEmployeeDetailDto(updatedEmployee);
    }
}
