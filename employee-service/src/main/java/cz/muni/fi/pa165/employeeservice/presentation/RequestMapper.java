package cz.muni.fi.pa165.employeeservice.presentation;

import cz.muni.fi.pa165.employeeservice.application.dto.CrewRequirementsDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeUserInputDto;
import cz.muni.fi.pa165.employeeservice.application.dto.TimeSlotReservationDto;
import cz.muni.fi.pa165.employeeservice.presentation.requests.CrewRequirementsRequest;
import cz.muni.fi.pa165.employeeservice.presentation.requests.EmployeeRequest;
import cz.muni.fi.pa165.employeeservice.presentation.requests.TimeSlotReservationRequest;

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

    public static TimeSlotReservationDto toTimeSlotDto(TimeSlotReservationRequest request) {
        return new TimeSlotReservationDto(
                request.from(),
                request.to(),
                request.reason()
        );
    }

    public static CrewRequirementsDto toCrewRequirementsDto(CrewRequirementsRequest request) {
        return new CrewRequirementsDto(
                toTimeSlotDto(request.timeSlotReservationRequest()),
                request.pilotQualifications(),
                request.flightAttendantQualifications(),
                request.crewLanguages()
        );
    }
}