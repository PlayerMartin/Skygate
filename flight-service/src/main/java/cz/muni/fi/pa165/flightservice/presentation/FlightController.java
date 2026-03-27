package cz.muni.fi.pa165.flightservice.presentation;

import cz.muni.fi.pa165.flightservice.application.dto.FlightCreateDTO;
import cz.muni.fi.pa165.flightservice.application.dto.FlightDTO;
import cz.muni.fi.pa165.flightservice.application.service.FlightService;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/flights")
public class FlightController {
    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @GetMapping
    public ResponseEntity<List<FlightDTO>> get(@ModelAttribute SearchFilter filter) {
        System.out.println(filter);
        return ResponseEntity.ok(flightService.get(filter));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FlightDTO> getById(@PathVariable int id) {
        FlightDTO result = flightService.get(id);
        if (result == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<FlightDTO> create(@RequestBody FlightCreateDTO createDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(flightService.create(createDto));
    }

    @PatchMapping("/{id}/depart")
    public ResponseEntity<FlightDTO> depart(@PathVariable int id) {
        FlightDTO result = flightService.depart(id);
        if (result == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{id}/delay")
    public ResponseEntity<FlightDTO> delay(@PathVariable int id) {
        FlightDTO result = flightService.delay(id);
        if (result == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<FlightDTO> complete(@PathVariable int id) {
        FlightDTO result = flightService.complete(id);
        if (result == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<FlightDTO> cancel(@PathVariable int id) {
        FlightDTO result = flightService.cancel(id);
        if (result == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{id}/origin")
    public ResponseEntity<FlightDTO> setOrigin(@PathVariable int id, @RequestParam int airportId) {
        FlightDTO result = flightService.setOrigin(id, airportId);
        if (result == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{id}/destination")
    public ResponseEntity<FlightDTO> setDestination(@PathVariable int id, @RequestParam int airportId) {
        FlightDTO result = flightService.setDestination(id, airportId);
        if (result == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{id}/gate-code")
    public ResponseEntity<FlightDTO> setGateCode(@PathVariable int id, @RequestParam String gateCode) {
        FlightDTO result = flightService.setGateCode(id, gateCode);
        if (result == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{id}/aircraft/{aircraftId}")
    public ResponseEntity<FlightDTO> reassignAircraft(@PathVariable int id, @PathVariable int aircraftId) {
        FlightDTO flight = flightService.reassignAircraft(id, aircraftId);
        if (flight == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(flight);
    }

    @PostMapping("/{id}/employees")
    public ResponseEntity<FlightDTO> addEmployees(@PathVariable int id, @RequestParam List<Integer> employeeIds) {
        FlightDTO flight = flightService.addEmployees(id, employeeIds);
        if (flight == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(flight);
    }

    @DeleteMapping("/{id}/employees")
    public ResponseEntity<FlightDTO> removeEmployees(@PathVariable int id, @RequestParam List<Integer> employeeIds) {
        FlightDTO flight = flightService.removeEmployees(id, employeeIds);
        if (flight == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(flight);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        if (!flightService.delete(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(Map.of("Argument-Error:", exception.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleIllegalState(IllegalStateException exception) {
        return ResponseEntity.badRequest().body(Map.of("State-Error", exception.getMessage()));
    }
}