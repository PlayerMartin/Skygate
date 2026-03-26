package cz.muni.fi.pa165.employeeservice.presentation.requests;

/**
 *
 * @author Vladimir Borek
 */
public final class RequestMapper {

    private RequestMapper() {
    }

    public static CreateEmployeeDto toCreateEmployeeDto(CreateEmployeeRequest request) {
        return new CreateEmployeeDto(
                request.firstName(),
                request.lastName(),
                request.role(),
                request.status(),
                request.qualifications(),
                request.languages()
        );
    }

    public static UpdateEmployeeDto toUpdateEmployeeDto(UpdateEmployeeRequest request) {
        return new UpdateEmployeeDto(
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