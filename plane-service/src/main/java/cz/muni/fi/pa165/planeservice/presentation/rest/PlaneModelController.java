package cz.muni.fi.pa165.planeservice.presentation.rest;

import cz.muni.fi.pa165.planeservice.application.dto.PlaneModelDto;
import cz.muni.fi.pa165.planeservice.application.facade.PlaneModelFacade;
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
public class PlaneModelController {
    private final PlaneModelFacade planeModelFacade;

    public PlaneModelController(PlaneModelFacade planeModelFacade) {
        this.planeModelFacade = planeModelFacade;
    }

    @GetMapping
    public List<PlaneModelDto> getAll() {
        return planeModelFacade.getAll();
    }

    @GetMapping("/{id}")
    public PlaneModelDto getById(@PathVariable int id) {
        return planeModelFacade.getById(id);
    }

    @GetMapping("/search")
    public List<PlaneModelDto> findByManufacturer(@RequestParam String manufacturer) {
        return planeModelFacade.findByManufacturer(manufacturer);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlaneModelDto create(@Valid @RequestBody PlaneModelRequest request) {
        return planeModelFacade.create(toDto(request));
    }

    @PutMapping("/{id}")
    public PlaneModelDto update(@PathVariable int id, @Valid @RequestBody PlaneModelRequest request) {
        return planeModelFacade.update(id, toDto(request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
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
