package cz.muni.fi.pa165.flightservice.presentation.rest;

import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.application.facade.FlightFacade;
import cz.muni.fi.pa165.flightservice.config.SecurityConfig;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import cz.muni.fi.pa165.flightservice.presentation.rest.requests.CreateFlightRequest;
import cz.muni.fi.pa165.flightservice.presentation.rest.requests.RequestMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flights")
@Tag(name = "Flights", description = "Flight management operations")
@SecurityRequirement(name = SecurityConfig.SECURITY_SCHEME_NAME)
public class FlightController {
    private final FlightFacade flightFacade;

    public FlightController(FlightFacade flightFacade) {
        this.flightFacade = flightFacade;
    }

    @GetMapping
    @Operation(summary = "Get all flights", description = "Returns a filtered list of flights based on search criteria")
    @ApiResponse(responseCode = "200", description = "List of flights retrieved")
    public ResponseEntity<List<FlightDTO>> get(@ModelAttribute SearchFilter filter) {
        return ResponseEntity.ok(flightFacade.get(filter));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a flight by ID")
    @ApiResponse(responseCode = "200", description = "Flight found")
    @ApiResponse(responseCode = "404", description = "Flight not found")
    public ResponseEntity<FlightDTO> getById(@PathVariable int id) {
        return flightFacade.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Create a new flight")
    @ApiResponse(responseCode = "201", description = "Flight created")
    @ApiResponse(responseCode = "400", description = "Invalid flight data")
    public ResponseEntity<FlightDTO> create(@Valid @RequestBody CreateFlightRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(flightFacade.create(RequestMapper.toDto(request)));
    }

    @PostMapping("/{id}/depart")
    @Operation(summary = "Depart a flight")
    @ApiResponse(responseCode = "200", description = "Flight departed")
    @ApiResponse(responseCode = "400", description = "Passenger count exceeds aircraft capacity")
    @ApiResponse(responseCode = "404", description = "Flight not found")
    @ApiResponse(responseCode = "409", description = "Flight is not in SCHEDULED or DELAYED status")
    public ResponseEntity<FlightDTO> depart(@PathVariable int id, @RequestParam int passengerCount) {
        return flightFacade.depart(id, passengerCount)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/delay")
    @Operation(summary = "Delay a flight")
    @ApiResponse(responseCode = "200", description = "Flight delayed")
    @ApiResponse(responseCode = "404", description = "Flight not found")
    @ApiResponse(responseCode = "409", description = "Flight is not in SCHEDULED status")
    public ResponseEntity<FlightDTO> delay(@PathVariable int id) {
        return flightFacade.delay(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/complete")
    @Operation(summary = "Mark a flight as completed")
    @ApiResponse(responseCode = "200", description = "Flight completed")
    @ApiResponse(responseCode = "404", description = "Flight not found")
    @ApiResponse(responseCode = "409", description = "Flight is not in IN_PROGRESS status")
    public ResponseEntity<FlightDTO> complete(@PathVariable int id) {
        return flightFacade.complete(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancel a flight")
    @ApiResponse(responseCode = "200", description = "Flight cancelled")
    @ApiResponse(responseCode = "404", description = "Flight not found")
    @ApiResponse(responseCode = "409", description = "Flight is not in SCHEDULED or DELAYED status")
    public ResponseEntity<FlightDTO> cancel(@PathVariable int id) {
        return flightFacade.cancel(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/origin")
    @Operation(summary = "Set the origin airport of a flight")
    @ApiResponse(responseCode = "200", description = "Origin airport updated")
    @ApiResponse(responseCode = "404", description = "Flight not found")
    @ApiResponse(responseCode = "409", description = "Flight is not in SCHEDULED status")
    public ResponseEntity<FlightDTO> setOrigin(@PathVariable int id, @RequestParam int airportId) {
        return flightFacade.setOrigin(id, airportId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/destination")
    @Operation(summary = "Set the destination airport of a flight")
    @ApiResponse(responseCode = "200", description = "Destination airport updated")
    @ApiResponse(responseCode = "404", description = "Flight not found")
    @ApiResponse(responseCode = "409", description = "Flight is not in SCHEDULED status")
    public ResponseEntity<FlightDTO> setDestination(@PathVariable int id, @RequestParam int airportId) {
        return flightFacade.setDestination(id, airportId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/departure-gate-code")
    @Operation(summary = "Set the departure gate code of a flight")
    @ApiResponse(responseCode = "200", description = "Departure gate code updated")
    @ApiResponse(responseCode = "404", description = "Flight not found")
    @ApiResponse(responseCode = "409", description = "Flight is not in SCHEDULED or DELAYED status")
    public ResponseEntity<FlightDTO> setDepartureGateCode(@PathVariable int id, @RequestParam String departureGateCode) {
        return flightFacade.setDepartureGateCode(id, departureGateCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/arrival-gate-code")
    @Operation(summary = "Set the arrival gate code of a flight")
    @ApiResponse(responseCode = "200", description = "Arrival gate code updated")
    @ApiResponse(responseCode = "404", description = "Flight not found")
    @ApiResponse(responseCode = "409", description = "Flight is not in SCHEDULED or DELAYED status")
    public ResponseEntity<FlightDTO> setArrivalGateCode(@PathVariable int id, @RequestParam String arrivalGateCode) {
        return flightFacade.setArrivalGateCode(id, arrivalGateCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/aircraft/{aircraftId}")
    @Operation(summary = "Reassign an aircraft to a flight")
    @ApiResponse(responseCode = "200", description = "Aircraft reassigned")
    @ApiResponse(responseCode = "404", description = "Flight not found")
    @ApiResponse(responseCode = "409", description = "Flight is not in SCHEDULED or DELAYED status")
    public ResponseEntity<FlightDTO> reassignAircraft(@PathVariable int id, @PathVariable int aircraftId) {
        return flightFacade.reassignAircraft(id, aircraftId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/pilot")
    @Operation(summary = "Assign a pilot to a flight")
    @ApiResponse(responseCode = "200", description = "Pilot assigned")
    @ApiResponse(responseCode = "404", description = "Flight not found")
    @ApiResponse(responseCode = "409", description = "Flight is not in SCHEDULED or DELAYED status")
    public ResponseEntity<FlightDTO> setPilot(@PathVariable int id, @RequestParam int pilotId) {
        return flightFacade.setPilot(id, pilotId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/copilot")
    @Operation(summary = "Assign a co-pilot to a flight")
    @ApiResponse(responseCode = "200", description = "Co-Pilot assigned")
    @ApiResponse(responseCode = "404", description = "Flight not found")
    @ApiResponse(responseCode = "409", description = "Flight is not in SCHEDULED or DELAYED status")
    public ResponseEntity<FlightDTO> setCoPilot(@PathVariable int id, @RequestParam int coPilotId) {
        return flightFacade.setCoPilot(id, coPilotId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/cabin-crew")
    @Operation(summary = "Add cabin crew members to a flight")
    @ApiResponse(responseCode = "200", description = "Cabin crew added")
    @ApiResponse(responseCode = "404", description = "Flight not found")
    @ApiResponse(responseCode = "409", description = "Flight is not in SCHEDULED or DELAYED status")
    public ResponseEntity<FlightDTO> addCabinCrew(@PathVariable int id, @RequestParam List<Integer> cabinCrewIds) {
        return flightFacade.addCabinCrew(id, cabinCrewIds)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}/cabin-crew")
    @Operation(summary = "Remove cabin crew members from a flight")
    @ApiResponse(responseCode = "200", description = "Cabin crew removed")
    @ApiResponse(responseCode = "404", description = "Flight not found")
    @ApiResponse(responseCode = "409", description = "Flight is not in SCHEDULED or DELAYED status")
    public ResponseEntity<FlightDTO> removeCabinCrew(@PathVariable int id, @RequestParam List<Integer> cabinCrewIds) {
        return flightFacade.removeCabinCrew(id, cabinCrewIds)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a flight")
    @ApiResponse(responseCode = "204", description = "Flight deleted")
    @ApiResponse(responseCode = "404", description = "Flight not found")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        if (!flightFacade.delete(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
