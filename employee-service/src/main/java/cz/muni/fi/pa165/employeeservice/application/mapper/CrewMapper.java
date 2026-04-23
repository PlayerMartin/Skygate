package cz.muni.fi.pa165.employeeservice.application.mapper;

import cz.muni.fi.pa165.employeeservice.application.dto.CrewDto;
import cz.muni.fi.pa165.employeeservice.application.dto.CrewRequirementsDto;
import cz.muni.fi.pa165.employeeservice.application.service.model.Crew;
import cz.muni.fi.pa165.employeeservice.application.service.model.CrewRequirements;

/**
 *
 * @author Vladimir Borek
 */
public class CrewMapper {
    private CrewMapper() {
    }

    public static CrewDto toCrewDto(Crew crew) {
        return new CrewDto(
                crew.pilots().stream()
                        .map(EmployeeMapper::toEmployeeSummaryDto)
                        .toList(),
                crew.flightAttendants().stream()
                        .map(EmployeeMapper::toEmployeeSummaryDto)
                        .toList()
        );
    }

    public static CrewRequirements toCrewRequirements(CrewRequirementsDto crewRequirementsDto) {
        return new CrewRequirements(
                TimeSlotReservationMapper.fromReservationDto(crewRequirementsDto.timeSlotReservationDto()),
                crewRequirementsDto.pilotQualifications(),
                crewRequirementsDto.flightAttendantQualifications(),
                crewRequirementsDto.crewLanguages());
    }
}
