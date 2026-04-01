package cz.muni.fi.pa165.employeeservice.application.mapper;

import cz.muni.fi.pa165.employeeservice.application.dto.TimeSlotDto;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlot;

/**
 *
 * @author Vladimir Borek
 */
public class TimeSlotMapper {
    private TimeSlotMapper() {
    }

    public static TimeSlotDto toUnavailabilitySlotDto(TimeSlot slot) {
        return new TimeSlotDto(
                slot.from(),
                slot.to()
        );
    }

    public static TimeSlot fromUnavailabilitySlotDto(TimeSlotDto dto) {
        return new TimeSlot(
                dto.from(),
                dto.to()
        );
    }
}
