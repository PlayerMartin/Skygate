package cz.muni.fi.pa165.flightservice.application.dto;

import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@Getter
@AllArgsConstructor
public class FlightCreateDTO {
    private int originId;
    private int destinationId;
    private String gateCode;
    private Instant scheduledDeparture;
    private Instant scheduledArrival;
    private int aircraftId;
    private int captainId;
    private int coPilotId;
    private List<Integer> cabinCrewIds;
    @Setter
    private Airport origin;
    @Setter
    private Airport destination;
    @Setter
    private Aircraft aircraft;
    @Setter
    private Employee captain;
    @Setter
    private Employee coPilot;
    @Setter
    private List<Employee> cabinCrew;

    public FlightCreateDTO(
            int originId,
            int destinationId,
            String gateCode,
            Instant scheduledDeparture,
            Instant scheduledArrival,
            int aircraftId,
            int captainId,
            int coPilotId,
            List<Integer> cabinCrewIds) {
        this.originId = originId;
        this.destinationId = destinationId;
        this.gateCode = gateCode;
        this.scheduledDeparture = scheduledDeparture;
        this.scheduledArrival = scheduledArrival;
        this.aircraftId = aircraftId;
        this.captainId = captainId;
        this.coPilotId = coPilotId;
        this.cabinCrewIds = cabinCrewIds;
    }
}