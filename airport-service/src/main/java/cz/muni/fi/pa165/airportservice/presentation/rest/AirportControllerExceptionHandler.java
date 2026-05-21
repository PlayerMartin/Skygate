package cz.muni.fi.pa165.airportservice.presentation.rest;

import cz.muni.fi.pa165.airportservice.application.exception.AirportCodeAlreadyExistsException;
import cz.muni.fi.pa165.airportservice.application.exception.AirportGateNotFoundException;
import cz.muni.fi.pa165.airportservice.application.exception.AirportNotFoundException;
import cz.muni.fi.pa165.airportservice.application.exception.UnknownTimeZoneException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice(assignableTypes = AirportController.class)
public class AirportControllerExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException exception) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(AirportCodeAlreadyExistsException.class)
    public ResponseEntity<Map<String, String>> handleAirportCodeAlreadyExists(AirportCodeAlreadyExistsException exception) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(UnknownTimeZoneException.class)
    public ResponseEntity<Map<String, String>> handleUnknownTimeZone(UnknownTimeZoneException exception) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(AirportNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(AirportNotFoundException exception) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(AirportGateNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleGateNotFound(AirportGateNotFoundException exception) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleDataIntegrityViolation() {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Invalid airport data"));
    }
}
