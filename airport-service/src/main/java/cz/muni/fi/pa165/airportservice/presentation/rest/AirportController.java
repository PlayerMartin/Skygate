package cz.muni.fi.pa165.airportservice.presentation.rest;

import cz.muni.fi.pa165.airportservice.application.dto.AirportDistanceDto;
import cz.muni.fi.pa165.airportservice.application.dto.AirportDto;
import cz.muni.fi.pa165.airportservice.application.dto.AirportLocalTimeDto;
import cz.muni.fi.pa165.airportservice.application.facade.AirportFacade;
import cz.muni.fi.pa165.airportservice.presentation.rest.requests.CreateAirportRequest;
import cz.muni.fi.pa165.airportservice.presentation.rest.requests.RequestMapper;
import cz.muni.fi.pa165.airportservice.presentation.rest.requests.UpdateAirportRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/airports")
public class AirportController {
    private final AirportFacade airportFacade;

    public AirportController(AirportFacade airportFacade) {
        this.airportFacade = airportFacade;
    }

    @GetMapping
    public ResponseEntity<List<AirportDto>> getAll() {
        return ResponseEntity.ok(airportFacade.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AirportDto> getById(@PathVariable int id) {
        return ResponseEntity.ok(airportFacade.getById(id));
    }

    @GetMapping("/{id}/local-time")
    public ResponseEntity<AirportLocalTimeDto> getLocalTime(@PathVariable int id) {
        return ResponseEntity.ok(airportFacade.getLocalTime(id));
    }

    @GetMapping("/distance")
    public ResponseEntity<AirportDistanceDto> getDistanceBetween(
            @RequestParam int fromId,
            @RequestParam int toId
    ) {
        return ResponseEntity.ok(airportFacade.getDistanceBetween(fromId, toId));
    }

    @PostMapping
    public ResponseEntity<AirportDto> create(@Valid @RequestBody CreateAirportRequest request) {
        AirportDto created = airportFacade.create(RequestMapper.toDto(request));

        return ResponseEntity
                .created(URI.create("/api/airports/" + created.id()))
                .body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AirportDto> update(@PathVariable int id, @Valid @RequestBody UpdateAirportRequest request) {
        return ResponseEntity.ok(airportFacade.update(id, RequestMapper.toDto(request)));
    }

    @PatchMapping("/{id}/waiting-passengers/add")
    public ResponseEntity<AirportDto> addWaitingPassengers(@PathVariable int id, @RequestParam int n) {
        return ResponseEntity.ok(airportFacade.addWaitingPassengers(id, n));
    }

    @PatchMapping("/{id}/waiting-passengers/reset")
    public ResponseEntity<AirportDto> resetWaitingPassengers(@PathVariable int id) {
        return ResponseEntity.ok(airportFacade.resetWaitingPassengers(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {
        airportFacade.delete(id);
    }
}
