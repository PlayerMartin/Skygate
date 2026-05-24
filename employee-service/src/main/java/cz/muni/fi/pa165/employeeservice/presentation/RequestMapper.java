package cz.muni.fi.pa165.employeeservice.presentation;

import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeUserInputDto;
import cz.muni.fi.pa165.employeeservice.presentation.requests.EmployeeRequest;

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
}