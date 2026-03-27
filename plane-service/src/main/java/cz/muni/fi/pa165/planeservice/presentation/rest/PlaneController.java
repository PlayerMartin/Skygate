package cz.muni.fi.pa165.planeservice.presentation.rest;

import cz.muni.fi.pa165.planeservice.application.dto.PlaneDto;
import cz.muni.fi.pa165.planeservice.application.dto.PlaneLandedDto;
import cz.muni.fi.pa165.planeservice.application.dto.PlaneRangeCheckDto;
import cz.muni.fi.pa165.planeservice.application.facade.PlaneFacade;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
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
import java.util.Map;

@RestController
@RequestMapping("/api/planes")
public class PlaneController {
    private final PlaneFacade planeFacade;

    public PlaneController(PlaneFacade planeFacade) {
        this.planeFacade = planeFacade;
    }

    @GetMapping
    public List<PlaneDto> getAll() {
        return planeFacade.getAll();
    }

    @GetMapping("/{id}")
    public PlaneDto getById(@PathVariable int id) {
        return planeFacade.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlaneDto create(@RequestBody PlaneRequest request) {
        return planeFacade.create(toDto(request));
    }

    @PutMapping("/{id}")
    public PlaneDto update(@PathVariable int id, @RequestBody PlaneRequest request) {
        return planeFacade.update(id, toDto(request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {
        planeFacade.delete(id);
    }

    @GetMapping("/{id}/can-reach")
    public PlaneRangeCheckDto canReach(@PathVariable int id, @RequestParam int distanceKm) {
        return planeFacade.canReach(id, distanceKm);
    }

    @PostMapping("/{id}/take-off")
    public PlaneDto takeOff(@PathVariable int id) {
        return planeFacade.takeOff(id);
    }

    @PostMapping("/{id}/landed")
    public PlaneLandedDto landed(@PathVariable int id) {
        return planeFacade.landed(id);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleIllegalArgument(IllegalArgumentException exception) {
        return Map.of("error", exception.getMessage());
    }

    private PlaneDto toDto(PlaneRequest request) {
        return new PlaneDto(
                request.id(),
                request.name(),
                request.manufacturer(),
                request.model(),
                request.capacity(),
                request.rangeKm(),
                request.speedKmh(),
                "AVAILABLE",
                null
        );
    }
}
