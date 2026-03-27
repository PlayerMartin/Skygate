package cz.muni.fi.pa165.employeeservice.presentation;

import cz.muni.fi.pa165.employeeservice.application.dto.CrewRequirementsDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeUserInputDto;
import cz.muni.fi.pa165.employeeservice.application.dto.TimeSlotDto;
import cz.muni.fi.pa165.employeeservice.presentation.requests.CrewRequirementsRequest;
import cz.muni.fi.pa165.employeeservice.presentation.requests.EmployeeRequest;
import cz.muni.fi.pa165.employeeservice.presentation.requests.TimeSlotRequest;

/**
 *
 * @author Vladimir Borek
 */
public final class RequestMapper {

    private RequestMapper() {
    }

    public static EmployeeUserInputDto toEmployeeUserInputDto(EmployeeRequest request) {
        return new EmployeeUserInputDto(
                request.firstName(),
                request.lastName(),
                request.role(),
                request.status(),
                request.qualifications(),
                request.languages()
        );
    }

    public static TimeSlotDto toTimeSlotDto(TimeSlotRequest request) {
        return new TimeSlotDto(
                request.from(),
                request.to()
        );
    }

    public static CrewRequirementsDto toCrewRequirementsDto(CrewRequirementsRequest request) {
        return new CrewRequirementsDto(
                request.from(),
                request.to(),
                request.captainQualifications(),
                request.copilotQualifications(),
                request.flightAttendantQualifications(),
                request.crewLanguages()
        );
    }
}