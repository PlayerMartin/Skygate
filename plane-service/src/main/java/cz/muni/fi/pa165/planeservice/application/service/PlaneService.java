package cz.muni.fi.pa165.planeservice.application.service;

import cz.muni.fi.pa165.planeservice.domain.model.Plane;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneStatus;
import cz.muni.fi.pa165.planeservice.domain.repository.PlaneRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Random;

@Service
public class PlaneService {
    private static final double MAINTENANCE_PROBABILITY = 0.2;
    private static final int MIN_MAINTENANCE_HOURS = 1;
    private static final int MAX_MAINTENANCE_HOURS = 12;

    private final PlaneRepository planeRepository;
    private final Random random;

    public PlaneService(PlaneRepository planeRepository) {
        this.planeRepository = planeRepository;
        this.random = new Random();
    }

    public Plane create(Plane plane) {
        return planeRepository.create(plane);
    }

    public Plane update(int id, Plane plane) {
        Plane existing = planeRepository.getById(id)
                .orElseThrow(() -> new IllegalArgumentException("Plane with id " + id + " does not exist"));

        Plane updated = new Plane(
                id,
                plane.getName(),
                plane.getManufacturer(),
                plane.getModel(),
                plane.getCapacity(),
                plane.getRangeKm(),
                plane.getSpeedKmh(),
                existing.getStatus(),
                existing.getMaintenanceUntil()
        );
        return planeRepository.update(id, updated);
    }

    public void delete(int id) {
        planeRepository.delete(id);
    }

    public List<Plane> getAll() {
        return planeRepository.getAll().stream()
                .map(this::resolveMaintenanceStatus)
                .toList();
    }

    public Plane getById(int id) {
        Plane plane = planeRepository.getById(id)
                .orElseThrow(() -> new IllegalArgumentException("Plane with id " + id + " does not exist"));
        return resolveMaintenanceStatus(plane);
    }

    public boolean canReach(int id, int distanceKm) {
        Plane plane = getById(id);
        return plane.getRangeKm() >= distanceKm;
    }

    public Plane takeOff(int id) {
        Plane plane = resolveMaintenanceStatus(
                planeRepository.getById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Plane with id " + id + " does not exist")));

        return switch (plane.getStatus()) {
            case AVAILABLE -> {
                Plane updated = plane.withStatus(PlaneStatus.IN_USE, null);
                planeRepository.update(id, updated);
                yield updated;
            }
            case IN_USE -> throw new IllegalArgumentException("Plane with id " + id + " is already in use");
            case IN_MAINTENANCE -> throw new IllegalArgumentException("Plane with id " + id + " is in maintenance");
            case CRASHED -> throw new IllegalArgumentException("Plane with id " + id + " is crashed");
        };
    }

    public Plane landed(int id) {
        Plane plane = planeRepository.getById(id)
                .orElseThrow(() -> new IllegalArgumentException("Plane with id " + id + " does not exist"));

        if (plane.getStatus() == PlaneStatus.CRASHED) {
            throw new IllegalArgumentException("Plane with id " + id + " is crashed and cannot land");
        }

        boolean maintenanceTriggered = random.nextDouble() < MAINTENANCE_PROBABILITY;

        Plane updatedPlane;
        if (maintenanceTriggered) {
            int durationHours = MIN_MAINTENANCE_HOURS + random.nextInt(MAX_MAINTENANCE_HOURS - MIN_MAINTENANCE_HOURS + 1);
            Instant maintenanceUntil = Instant.now().plus(durationHours, ChronoUnit.HOURS);
            updatedPlane = plane.withStatus(PlaneStatus.IN_MAINTENANCE, maintenanceUntil);
        } else {
            updatedPlane = plane.withStatus(PlaneStatus.AVAILABLE, null);
        }

        planeRepository.update(id, updatedPlane);
        return updatedPlane;
    }

    private Plane resolveMaintenanceStatus(Plane plane) {
        if (plane.getStatus() == PlaneStatus.IN_MAINTENANCE
                && plane.getMaintenanceUntil() != null
                && Instant.now().isAfter(plane.getMaintenanceUntil())) {
            Plane resolved = plane.withStatus(PlaneStatus.AVAILABLE, null);
            planeRepository.update(plane.getId(), resolved);
            return resolved;
        }
        return plane;
    }
}
