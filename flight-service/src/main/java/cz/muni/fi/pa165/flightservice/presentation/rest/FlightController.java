package cz.muni.fi.pa165.flightservice.presentation.rest;

import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.application.facade.FlightFacade;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import cz.muni.fi.pa165.flightservice.presentation.rest.requests.CreateFlightRequest;
import cz.muni.fi.pa165.flightservice.presentation.rest.requests.RequestMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flights")
public class FlightController {
    private final FlightFacade flightFacade;

    public FlightController(FlightFacade flightService) {
        this.flightFacade = flightService;
    }

    @GetMapping
    public ResponseEntity<List<FlightDTO>> get(@ModelAttribute SearchFilter filter) {
        return ResponseEntity.ok(flightFacade.get(filter));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FlightDTO> getById(@PathVariable int id) {
        return flightFacade.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<FlightDTO> create(@Valid @RequestBody CreateFlightRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(flightFacade.create(RequestMapper.toDto(request)));
    }

    @PostMapping("/{id}/depart")
    public ResponseEntity<FlightDTO> depart(@PathVariable int id, @RequestParam int passangerCount) {
        return flightFacade.depart(id, passangerCount)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/delay")
    public ResponseEntity<FlightDTO> delay(@PathVariable int id) {
        return flightFacade.delay(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<FlightDTO> complete(@PathVariable int id) {
        return flightFacade.complete(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<FlightDTO> cancel(@PathVariable int id) {
        return flightFacade.cancel(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/origin")
    public ResponseEntity<FlightDTO> setOrigin(@PathVariable int id, @RequestParam int airportId) {
        return flightFacade.setOrigin(id, airportId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/destination")
    public ResponseEntity<FlightDTO> setDestination(@PathVariable int id, @RequestParam int airportId) {
        return flightFacade.setDestination(id, airportId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/gate-code")
    public ResponseEntity<FlightDTO> setGateCode(@PathVariable int id, @RequestParam String gateCode) {
        return flightFacade.setGateCode(id, gateCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/aircraft/{aircraftId}")
    public ResponseEntity<FlightDTO> reassignAircraft(@PathVariable int id, @PathVariable int aircraftId) {
        return flightFacade.reassignAircraft(id, aircraftId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/captain")
    public ResponseEntity<FlightDTO> setCaptain(@PathVariable int id, @RequestParam int captainId) {
        return flightFacade.setCaptain(id, captainId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/first-officer")
    public ResponseEntity<FlightDTO> setCoPilot(@PathVariable int id, @RequestParam int coPilotId) {
        return flightFacade.setCoPilot(id, coPilotId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/cabin-crew")
    public ResponseEntity<FlightDTO> addCabinCrew(@PathVariable int id, @RequestParam List<Integer> cabinCrewIds) {
        return flightFacade.addCabinCrew(id, cabinCrewIds)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}/cabin-crew")
    public ResponseEntity<FlightDTO> removeCabinCrew(@PathVariable int id, @RequestParam List<Integer> cabinCrewIds) {
        return flightFacade.removeCabinCrew(id, cabinCrewIds)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        if (!flightFacade.delete(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
