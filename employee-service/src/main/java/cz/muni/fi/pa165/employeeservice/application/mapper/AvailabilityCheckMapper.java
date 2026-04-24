package cz.muni.fi.pa165.employeeservice.application.mapper;

import cz.muni.fi.pa165.employeeservice.application.dto.AvailabilityCheckDto;
import cz.muni.fi.pa165.employeeservice.application.service.model.AvailabilityCheck;

/**
 *
 * @author Vladimir Borek
 */
public class AvailabilityCheckMapper {
    private AvailabilityCheckMapper() {
    }

    public static AvailabilityCheck fromAvailabilityCheckDto(AvailabilityCheckDto availabilityCheckDto) {
        return new AvailabilityCheck(availabilityCheckDto.available(), availabilityCheckDto.violationReason());
    }

    public static AvailabilityCheckDto toAvailabilityCheckDto(AvailabilityCheck availabilityCheck) {
        return new AvailabilityCheckDto(availabilityCheck.available(), availabilityCheck.violationReason());
    }
}
