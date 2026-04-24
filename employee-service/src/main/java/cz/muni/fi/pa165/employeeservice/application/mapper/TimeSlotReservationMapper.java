package cz.muni.fi.pa165.employeeservice.application.mapper;

import cz.muni.fi.pa165.employeeservice.application.dto.TimeSlotReservationDto;
import cz.muni.fi.pa165.employeeservice.domain.model.TimeSlotReservation;

/**
 *
 * @author Vladimir Borek
 */
public class TimeSlotReservationMapper {
    private TimeSlotReservationMapper() {
    }

    public static TimeSlotReservationDto toReservationDto(TimeSlotReservation timeSlotReservation) {
        return new TimeSlotReservationDto(
                timeSlotReservation.from(),
                timeSlotReservation.to(),
                timeSlotReservation.reason()
        );
    }

    public static TimeSlotReservation fromReservationDto(TimeSlotReservationDto timeSlotReservationDto) {
        return new TimeSlotReservation(
                timeSlotReservationDto.from(),
                timeSlotReservationDto.to(),
                timeSlotReservationDto.reason()
        );
    }
}
