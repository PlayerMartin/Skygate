package cz.muni.fi.pa165.employeeservice.application.mapper;

import cz.muni.fi.pa165.employeeservice.application.dto.CrewDto;
import cz.muni.fi.pa165.employeeservice.application.service.model.Crew;

/**
 *
 * @author Vladimir Borek
 */
public class CrewMapper {
    private CrewMapper() {
    }

    public static CrewDto toCrewDto(Crew crew) {
        return new CrewDto(
                crew.captains().stream()
                        .map(EmployeeMapper::toEmployeeSummaryDto)
                        .toList(),
                crew.copilots().stream()
                        .map(EmployeeMapper::toEmployeeSummaryDto)
                        .toList(),
                crew.flightAttendants().stream()
                        .map(EmployeeMapper::toEmployeeSummaryDto)
                        .toList(),
                crew.captainQualifications(),
                crew.copilotQualifications(),
                crew.flightAttendantQualifications(),
                crew.crewLanguages()
        );
    }

    public static Crew fromCrewDto(CrewDto dto) {
        return new Crew(
                dto.captains().stream()
                        .map(EmployeeMapper::fromEmployeeSummaryDto)
                        .toList(),
                dto.copilots().stream()
                        .map(EmployeeMapper::fromEmployeeSummaryDto)
                        .toList(),
                dto.flightAttendants().stream()
                        .map(EmployeeMapper::fromEmployeeSummaryDto)
                        .toList(),
                dto.captainQualifications(),
                dto.copilotQualifications(),
                dto.flightAttendantQualifications(),
                dto.crewLanguages()
        );
    }
}
