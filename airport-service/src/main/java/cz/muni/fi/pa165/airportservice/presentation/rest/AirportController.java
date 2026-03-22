package cz.muni.fi.pa165.airportservice.presentation.rest;

import cz.muni.fi.pa165.airportservice.application.dto.AirportDto;
import cz.muni.fi.pa165.airportservice.application.dto.AirportDistanceDto;
import cz.muni.fi.pa165.airportservice.application.dto.AirportLocalTimeDto;
import cz.muni.fi.pa165.airportservice.application.service.AirportService;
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
@RequestMapping("/api/airports")
public class AirportController {
    private final AirportService airportService;

    public AirportController(AirportService airportService) {
        this.airportService = airportService;
    }

    @GetMapping
    public List<AirportDto> getAll() {
        return airportService.getAll();
    }

    @GetMapping("/{id}")
    public AirportDto getById(@PathVariable int id) {
        return airportService.getById(id);
    }

    @GetMapping("/{id}/local-time")
    public AirportLocalTimeDto getLocalTime(@PathVariable int id) {
        return airportService.getLocalTime(id);
    }

    @GetMapping("/distance")
    public AirportDistanceDto getDistanceBetween(
            @RequestParam int fromId,
            @RequestParam int toId
    ) {
        return airportService.getDistanceBetween(fromId, toId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AirportDto create(@RequestBody AirportRequest request) {
        return airportService.create(toDto(request));
    }

    @PutMapping("/{id}")
    public AirportDto update(@PathVariable int id, @RequestBody AirportRequest request) {
        return airportService.update(id, toDto(request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {
        airportService.delete(id);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleIllegalArgument(IllegalArgumentException exception) {
        return Map.of("error", exception.getMessage());
    }

    private AirportDto toDto(AirportRequest request) {
        return new AirportDto(
                request.id(),
                request.country(),
                request.city(),
                request.airportCode(),
                request.timeZone(),
                request.xCoordinate(),
                request.yCoordinate()
        );
    }
}
