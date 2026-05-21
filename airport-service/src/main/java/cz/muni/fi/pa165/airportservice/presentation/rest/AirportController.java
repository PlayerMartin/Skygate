package cz.muni.fi.pa165.airportservice.presentation.rest;

import cz.muni.fi.pa165.airportservice.application.dto.AirportDistanceDto;
import cz.muni.fi.pa165.airportservice.application.dto.AirportDto;
import cz.muni.fi.pa165.airportservice.application.dto.AirportLocalTimeDto;
import cz.muni.fi.pa165.airportservice.application.facade.AirportFacade;
import cz.muni.fi.pa165.airportservice.config.SecurityConfig;
import cz.muni.fi.pa165.airportservice.presentation.rest.requests.CreateAirportGateRequest;
import cz.muni.fi.pa165.airportservice.presentation.rest.requests.CreateAirportRequest;
import cz.muni.fi.pa165.airportservice.presentation.rest.requests.RequestMapper;
import cz.muni.fi.pa165.airportservice.presentation.rest.requests.UpdateAirportRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/airports")
@Tag(name = "Airports", description = "Airport management operations")
@SecurityRequirement(name = SecurityConfig.SECURITY_SCHEME_NAME)
public class AirportController {
    private final AirportFacade airportFacade;

    public AirportController(AirportFacade airportFacade) {
        this.airportFacade = airportFacade;
    }

    @GetMapping
    @Operation(summary = "Get all airports")
    public ResponseEntity<List<AirportDto>> getAll() {
        return ResponseEntity.ok(airportFacade.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an airport by ID")
    @ApiResponse(responseCode = "200", description = "Airport found")
    @ApiResponse(responseCode = "404", description = "Airport not found")
    public ResponseEntity<AirportDto> getById(@PathVariable int id) {
        return ResponseEntity.ok(airportFacade.getById(id));
    }

    @GetMapping("/{id}/local-time")
    @Operation(summary = "Get local time at an airport")
    @ApiResponse(responseCode = "200", description = "Local time retrieved")
    @ApiResponse(responseCode = "404", description = "Airport not found")
    public ResponseEntity<AirportLocalTimeDto> getLocalTime(@PathVariable int id) {
        return ResponseEntity.ok(airportFacade.getLocalTime(id));
    }

    @GetMapping("/distance")
    @Operation(summary = "Get distance between two airports")
    @ApiResponse(responseCode = "200", description = "Distance calculated")
    @ApiResponse(responseCode = "404", description = "One or both airports not found")
    public ResponseEntity<AirportDistanceDto> getDistanceBetween(
            @RequestParam int fromId,
            @RequestParam int toId
    ) {
        return ResponseEntity.ok(airportFacade.getDistanceBetween(fromId, toId));
    }

    @PostMapping
    @Operation(summary = "Create a new airport")
    @ApiResponse(responseCode = "201", description = "Airport created")
    @ApiResponse(responseCode = "400", description = "Invalid airport data")
    public ResponseEntity<AirportDto> create(@Valid @RequestBody CreateAirportRequest request) {
        AirportDto created = airportFacade.create(RequestMapper.toDto(request));

        return ResponseEntity
                .created(URI.create("/api/airports/" + created.id()))
                .body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing airport")
    @ApiResponse(responseCode = "200", description = "Airport updated")
    @ApiResponse(responseCode = "400", description = "Invalid airport data")
    @ApiResponse(responseCode = "404", description = "Airport not found")
    public ResponseEntity<AirportDto> update(@PathVariable int id, @Valid @RequestBody UpdateAirportRequest request) {
        return ResponseEntity.ok(airportFacade.update(id, RequestMapper.toDto(request)));
    }

    @PostMapping("/{id}/gates")
    @Operation(summary = "Add a gate to an airport")
    @ApiResponse(responseCode = "200", description = "Gate added")
    @ApiResponse(responseCode = "400", description = "Invalid gate data")
    @ApiResponse(responseCode = "404", description = "Airport not found")
    public ResponseEntity<AirportDto> addGate(
            @PathVariable int id,
            @Valid @RequestBody CreateAirportGateRequest request
    ) {
        return ResponseEntity.ok(airportFacade.addGate(id, RequestMapper.toDto(request)));
    }

    @DeleteMapping("/{id}/gates/{gateId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove a gate from an airport")
    @ApiResponse(responseCode = "204", description = "Gate removed")
    @ApiResponse(responseCode = "404", description = "Airport or gate not found")
    public void removeGate(@PathVariable int id, @PathVariable int gateId) {
        airportFacade.removeGate(id, gateId);
    }

    @PatchMapping("/{id}/waiting-passengers/add")
    @Operation(summary = "Add waiting passengers to an airport")
    @ApiResponse(responseCode = "200", description = "Waiting passengers updated")
    @ApiResponse(responseCode = "400", description = "Invalid passenger count")
    @ApiResponse(responseCode = "404", description = "Airport not found")
    public ResponseEntity<AirportDto> addWaitingPassengers(@PathVariable int id, @RequestParam int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Number of waiting passengers to add must not be negative");
        }

        return ResponseEntity.ok(airportFacade.addWaitingPassengers(id, n));
    }

    @PatchMapping("/{id}/waiting-passengers/reset")
    @Operation(summary = "Reset waiting passengers at an airport")
    @ApiResponse(responseCode = "200", description = "Waiting passengers reset")
    @ApiResponse(responseCode = "404", description = "Airport not found")
    public ResponseEntity<AirportDto> resetWaitingPassengers(@PathVariable int id) {
        return ResponseEntity.ok(airportFacade.resetWaitingPassengers(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete an airport")
    @ApiResponse(responseCode = "204", description = "Airport deleted")
    @ApiResponse(responseCode = "404", description = "Airport not found")
    public void delete(@PathVariable int id) {
        airportFacade.delete(id);
    }
}
