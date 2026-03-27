package cz.muni.fi.pa165.employeeservice.application.facade;

import cz.muni.fi.pa165.employeeservice.application.dto.AvailabilityCheckDto;
import cz.muni.fi.pa165.employeeservice.application.dto.CrewDto;
import cz.muni.fi.pa165.employeeservice.application.dto.CrewRequirementsDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeDetailDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeSummaryDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeUserInputDto;
import cz.muni.fi.pa165.employeeservice.application.dto.TimeSlotDto;
import cz.muni.fi.pa165.employeeservice.application.mapper.CrewMapper;
import cz.muni.fi.pa165.employeeservice.application.mapper.EmployeeMapper;
import cz.muni.fi.pa165.employeeservice.application.mapper.SlotMapper;
import cz.muni.fi.pa165.employeeservice.application.service.EmployeeService;
import cz.muni.fi.pa165.employeeservice.application.service.PlanningService;
import cz.muni.fi.pa165.employeeservice.application.service.model.Crew;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlot;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 *
 * @author Vladimir Borek
 */
@Component
public class EmployeeFacade {
    private final EmployeeService employeeService;
    private final PlanningService planningService;

    public EmployeeFacade(EmployeeService employeeService, PlanningService planningService) {
        this.employeeService = employeeService;
        this.planningService = planningService;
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

    public EmployeeDetailDto addUnavailabilitySlot(Integer employeeId, TimeSlotDto dto) {
        TimeSlot slot = SlotMapper.fromUnavailabilitySlotDto(dto);
        Employee updated = employeeService.addUnavailabilitySlot(employeeId, slot);
        return EmployeeMapper.toEmployeeDetailDto(updated);
    }

    public CrewDto findEligibleCrew(CrewRequirementsDto requirementsDto) {
        Crew crew = planningService.findEligibleCrew(
                requirementsDto.from(),
                requirementsDto.to(),
                requirementsDto.captainQualifications(),
                requirementsDto.copilotQualifications(),
                requirementsDto.flightAttendantQualifications(),
                requirementsDto.crewLanguages()
        );

        return CrewMapper.toCrewDto(crew);
    }

    public AvailabilityCheckDto checkAvailability(Integer employeeId, TimeSlotDto dto) {
        boolean available = planningService.isAvailableInInterval(
                employeeId,
                dto.from(),
                dto.to()
        );

        return new AvailabilityCheckDto(available);
    }
}
