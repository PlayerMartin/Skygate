package cz.muni.fi.pa165.planeservice.presentation.rest;

import cz.muni.fi.pa165.planeservice.application.dto.PlaneModelDto;
import cz.muni.fi.pa165.planeservice.application.facade.PlaneModelFacade;
import cz.muni.fi.pa165.planeservice.config.SecurityConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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

@RestController
@RequestMapping("/api/plane-models")
@Tag(name = "Plane Models", description = "Plane model management operations")
@SecurityRequirement(name = SecurityConfig.SECURITY_SCHEME_NAME)
public class PlaneModelController {
    private final PlaneModelFacade planeModelFacade;

    public PlaneModelController(PlaneModelFacade planeModelFacade) {
        this.planeModelFacade = planeModelFacade;
    }

    @GetMapping
    @Operation(summary = "Get all plane models")
    public List<PlaneModelDto> getAll() {
        return planeModelFacade.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a plane model by ID")
    @ApiResponse(responseCode = "200", description = "Plane model found")
    @ApiResponse(responseCode = "404", description = "Plane model not found")
    public PlaneModelDto getById(@PathVariable int id) {
        return planeModelFacade.getById(id);
    }

    @GetMapping("/search")
    @Operation(summary = "Search plane models by manufacturer")
    public List<PlaneModelDto> findByManufacturer(@RequestParam String manufacturer) {
        return planeModelFacade.findByManufacturer(manufacturer);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new plane model")
    @ApiResponse(responseCode = "201", description = "Plane model created")
    public PlaneModelDto create(@Valid @RequestBody PlaneModelRequest request) {
        return planeModelFacade.create(toDto(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing plane model")
    @ApiResponse(responseCode = "200", description = "Plane model updated")
    @ApiResponse(responseCode = "404", description = "Plane model not found")
    public PlaneModelDto update(@PathVariable int id, @Valid @RequestBody PlaneModelRequest request) {
        return planeModelFacade.update(id, toDto(request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a plane model")
    @ApiResponse(responseCode = "204", description = "Plane model deleted")
    @ApiResponse(responseCode = "404", description = "Plane model not found")
    public void delete(@PathVariable int id) {
        planeModelFacade.delete(id);
    }

    private PlaneModelDto toDto(PlaneModelRequest request) {
        return new PlaneModelDto(
                null,
                request.manufacturer(),
                request.name(),
                request.capacity(),
                request.rangeKm(),
                request.speedKmh()
        );
    }
}
