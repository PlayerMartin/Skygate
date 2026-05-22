package cz.muni.fi.pa165.planeservice.application.service;

import cz.muni.fi.pa165.planeservice.application.messaging.PlaneEventPublisher;
import cz.muni.fi.pa165.planeservice.domain.exception.PlaneNotFoundException;
import cz.muni.fi.pa165.planeservice.domain.model.Plane;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneModel;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneStatus;
import cz.muni.fi.pa165.planeservice.domain.repository.PlaneRepository;
import cz.muni.fi.pa165.shared.messaging.events.plane.PlaneCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.plane.PlaneUpdatedEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Service
public class PlaneService {
    private static final double MAINTENANCE_PROBABILITY = 0.2;
    private static final int MIN_MAINTENANCE_HOURS = 1;
    private static final int MAX_MAINTENANCE_HOURS = 12;

    private final PlaneRepository planeRepository;
    private final PlaneEventPublisher eventPublisher;
    private final Random random;

    public PlaneService(PlaneRepository planeRepository, PlaneEventPublisher eventPublisher) {
        this.planeRepository = planeRepository;
        this.eventPublisher = eventPublisher;
        this.random = new Random();
    }

    private static PlaneCreatedEvent toPlaneCreatedEvent(Plane plane) {
        return new PlaneCreatedEvent(
                UUID.randomUUID(),
                plane.getId(),
                plane.getRegistrationCode(),
                plane.getModel().getName(),
                plane.getModel().getCapacity(),
                plane.getModel().getRangeKm(),
                plane.getModel().getSpeedKmh()
        );
    }

    @Transactional
    public Plane create(String registrationCode, PlaneModel model) {
        Plane plane = new Plane(null, registrationCode, model, PlaneStatus.AVAILABLE, null);
        Plane saved = planeRepository.create(plane);
        publishPlaneCreatedEvent(saved);
        return saved;
    }

    @Transactional
    public Plane update(int id, String registrationCode, PlaneModel model) {
        Plane existing = planeRepository.getById(id)
                .orElseThrow(() -> new PlaneNotFoundException(id));

        Plane updated = new Plane(
                id,
                registrationCode,
                model,
                existing.getStatus(),
                existing.getMaintenanceUntil()
        );
        Plane saved = planeRepository.update(updated);
        publishPlaneUpdatedEvent(saved);
        return saved;
    }

    @Transactional
    public void delete(int id) {
        planeRepository.getById(id)
                .orElseThrow(() -> new PlaneNotFoundException(id));
        planeRepository.delete(id);
    }

    @Transactional(readOnly = true)
    public List<Plane> getAll() {
        return planeRepository.getAll();
    }

    @Transactional(readOnly = true)
    public Plane getById(int id) {
        return planeRepository.getById(id)
                .orElseThrow(() -> new PlaneNotFoundException(id));
    }

    public boolean canReach(Plane plane, int distanceKm) {
        return plane.getModel().getRangeKm() >= distanceKm;
    }

    @Transactional
    public Plane takeOff(int id) {
        Plane plane = planeRepository.getById(id)
                .orElseThrow(() -> new PlaneNotFoundException(id));

        return switch (plane.getStatus()) {
            case AVAILABLE -> {
                Plane updated = plane.withStatus(PlaneStatus.IN_USE, null);
                planeRepository.update(updated);
                yield updated;
            }
            case IN_USE -> throw new IllegalArgumentException("Plane with id " + id + " is already in use");
            case IN_MAINTENANCE -> throw new IllegalArgumentException("Plane with id " + id + " is in maintenance");
            case CRASHED -> throw new IllegalArgumentException("Plane with id " + id + " is crashed");
        };
    }

    @Transactional
    public void releaseIfInUse(int id) {
        planeRepository.getById(id).ifPresent(plane -> {
            if (plane.getStatus() == PlaneStatus.IN_USE) {
                planeRepository.update(plane.withStatus(PlaneStatus.AVAILABLE, null));
            }
        });
    }

    @Transactional
    public Plane landed(int id) {
        Plane plane = planeRepository.getById(id)
                .orElseThrow(() -> new PlaneNotFoundException(id));

        if (plane.getStatus() != PlaneStatus.IN_USE) {
            throw new IllegalArgumentException("Plane with id " + id + " is not in use and cannot land");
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

        planeRepository.update(updatedPlane);
        return updatedPlane;
    }

    @Transactional
    public void publishPlaneUpdatedForModel(int modelId) {
        planeRepository.getAll().stream()
                .filter(p -> p.getModel().getId().equals(modelId))
                .forEach(this::publishPlaneUpdatedEvent);
    }

    private void publishPlaneCreatedEvent(Plane plane) {
        eventPublisher.publishPlaneCreated(toPlaneCreatedEvent(plane));
    }

    private void publishPlaneUpdatedEvent(Plane plane) {
        eventPublisher.publishPlaneUpdated(new PlaneUpdatedEvent(
                UUID.randomUUID(),
                plane.getId(),
                plane.getModel().getName(),
                plane.getModel().getCapacity(),
                plane.getModel().getRangeKm(),
                plane.getModel().getSpeedKmh()
        ));
    }
}