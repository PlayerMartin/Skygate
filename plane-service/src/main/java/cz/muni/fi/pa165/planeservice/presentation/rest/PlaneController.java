package cz.muni.fi.pa165.planeservice.presentation.rest;

import cz.muni.fi.pa165.planeservice.application.dto.PlaneDto;
import cz.muni.fi.pa165.planeservice.application.dto.PlaneLandedDto;
import cz.muni.fi.pa165.planeservice.application.dto.PlaneRangeCheckDto;
import cz.muni.fi.pa165.planeservice.application.facade.PlaneFacade;
import cz.muni.fi.pa165.planeservice.config.SecurityConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/planes")
@Tag(name = "Planes", description = "Plane management operations")
@SecurityRequirement(name = SecurityConfig.SECURITY_SCHEME_NAME)
public class PlaneController {
    private final PlaneFacade planeFacade;

    public PlaneController(PlaneFacade planeFacade) {
        this.planeFacade = planeFacade;
    }

    @GetMapping
    @Operation(summary = "Get all planes")
    public List<PlaneDto> getAll() {
        return planeFacade.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a plane by ID")
    @ApiResponse(responseCode = "200", description = "Plane found")
    @ApiResponse(responseCode = "404", description = "Plane not found")
    public PlaneDto getById(@PathVariable int id) {
        return planeFacade.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new plane")
    @ApiResponse(responseCode = "201", description = "Plane created")
    @ApiResponse(responseCode = "404", description = "Plane model not found")
    public PlaneDto create(@Valid @RequestBody PlaneRequest request) {
        return planeFacade.create(request.registrationCode(), request.modelId());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing plane")
    @ApiResponse(responseCode = "200", description = "Plane updated")
    @ApiResponse(responseCode = "404", description = "Plane or plane model not found")
    public PlaneDto update(@PathVariable int id, @Valid @RequestBody PlaneRequest request) {
        return planeFacade.update(id, request.registrationCode(), request.modelId());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a plane")
    @ApiResponse(responseCode = "204", description = "Plane deleted")
    @ApiResponse(responseCode = "404", description = "Plane not found")
    public void delete(@PathVariable int id) {
        planeFacade.delete(id);
    }

    @GetMapping("/{id}/can-reach")
    @Operation(summary = "Check if a plane can reach a given distance")
    @ApiResponse(responseCode = "200", description = "Range check result")
    @ApiResponse(responseCode = "404", description = "Plane not found")
    public PlaneRangeCheckDto canReach(@PathVariable int id,
                                       @RequestParam @Positive(message = "distanceKm must be positive") int distanceKm) {
        return planeFacade.canReach(id, distanceKm);
    }

    @PostMapping("/{id}/take-off")
    @Operation(summary = "Mark a plane as taken off")
    @ApiResponse(responseCode = "200", description = "Plane is now in use")
    @ApiResponse(responseCode = "400", description = "Plane cannot take off in its current status")
    @ApiResponse(responseCode = "404", description = "Plane not found")
    public PlaneDto takeOff(@PathVariable int id) {
        return planeFacade.takeOff(id);
    }

    @PostMapping("/{id}/landed")
    @Operation(summary = "Mark a plane as landed")
    @ApiResponse(responseCode = "200", description = "Plane landed, may trigger maintenance")
    @ApiResponse(responseCode = "400", description = "Plane is not in use")
    @ApiResponse(responseCode = "404", description = "Plane not found")
    public PlaneLandedDto landed(@PathVariable int id) {
        return planeFacade.landed(id);
    }
}
