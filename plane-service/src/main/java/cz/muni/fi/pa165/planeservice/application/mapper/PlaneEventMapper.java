package cz.muni.fi.pa165.planeservice.application.mapper;

import cz.muni.fi.pa165.planeservice.domain.model.Plane;
import cz.muni.fi.pa165.shared.messaging.events.plane.PlaneCreatedEvent;
import cz.muni.fi.pa165.shared.messaging.events.plane.PlaneUpdatedEvent;

import java.util.UUID;

public final class PlaneEventMapper {
    private PlaneEventMapper() {
    }

    public static PlaneCreatedEvent toCreatedEvent(Plane plane) {
        return new PlaneCreatedEvent(
                UUID.randomUUID(),
                plane.getId(),
                plane.getRegistrationCode(),
                plane.getModel().getName(),
                plane.getModel().getCapacity(),
                plane.getModel().getRangeKm(),
                plane.getModel().getSpeedKmh());
    }

    public static PlaneUpdatedEvent toUpdatedEvent(Plane plane) {
        return new PlaneUpdatedEvent(
                UUID.randomUUID(),
                plane.getId(),
                plane.getModel().getName(),
                plane.getModel().getCapacity(),
                plane.getModel().getRangeKm(),
                plane.getModel().getSpeedKmh());
    }
}
