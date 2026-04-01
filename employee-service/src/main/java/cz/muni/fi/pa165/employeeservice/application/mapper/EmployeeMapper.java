package cz.muni.fi.pa165.employeeservice.application.mapper;

import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeDetailDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeSummaryDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeUserInputDto;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;

/**
 *
 * @author Vladimir Borek
 */
public class EmployeeMapper {
    private EmployeeMapper() {
    }

    public static EmployeeSummaryDto toEmployeeSummaryDto(Employee employee) {
        return new EmployeeSummaryDto(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getRole(),
                employee.getStatus()
        );
    }

    public static EmployeeDetailDto toEmployeeDetailDto(Employee employee) {
        return new EmployeeDetailDto(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getRole(),
                employee.getStatus(),
                employee.getQualifications(),
                employee.getLanguages(),
                employee.getTimeSlotReservations().stream()
                        .map(TimeSlotReservationMapper::toUnavailabilitySlotDto)
                        .toList()
        );
    }

    public static Employee fromEmployeeDetailDto(EmployeeDetailDto dto) {
        Employee employee = new Employee(
                dto.id(),
                dto.firstName(),
                dto.lastName(),
                dto.status(),
                dto.role()
        );

        dto.qualifications().forEach(employee::addQualification);
        dto.languages().forEach(employee::addLanguage);
        dto.unavailabilitySlots().stream()
                .map(TimeSlotReservationMapper::fromUnavailabilitySlotDto)
                .forEach(employee::addTimeSlotReservation);

        return employee;
    }

    public static Employee fromEmployeeUserInputDto(EmployeeUserInputDto dto) {
        Employee employee = new Employee(
                dto.firstName(),
                dto.lastName(),
                dto.status(),
                dto.role());

        dto.qualifications().forEach(employee::addQualification);
        dto.languages().forEach(employee::addLanguage);
        return employee;
    }

    public static Employee fromEmployeeSummaryDto(EmployeeSummaryDto dto) {
        return new Employee(
                dto.id(),
                dto.firstName(),
                dto.lastName(),
                dto.status(),
                dto.role()
        );
    }
}
