package cz.muni.fi.pa165.employeeservice.presentation;

import cz.muni.fi.pa165.employeeservice.application.dto.CrewRequirementsDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeUserInputDto;
import cz.muni.fi.pa165.employeeservice.application.dto.TimeSlotReservationDto;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlotReservation;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Reason;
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
                new TimeSlotReservation(request.from(), request.to(), Reason.WORK),
                request.captainQualifications(),
                request.flightAttendantQualifications(),
                request.crewLanguages()
        );
    }
}