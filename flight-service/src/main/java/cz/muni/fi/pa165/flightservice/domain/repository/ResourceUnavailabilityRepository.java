package cz.muni.fi.pa165.flightservice.domain.repository;

import cz.muni.fi.pa165.flightservice.domain.model.ResourceType;
import cz.muni.fi.pa165.flightservice.domain.model.ResourceUnavailability;

import java.time.Instant;
import java.util.List;

public interface ResourceUnavailabilityRepository {
    List<ResourceUnavailability> findOverlapping(
            ResourceType resourceType,
            String resourceId,
            Instant startsAt,
            Instant endsAt,
            Integer excludedFlightId);

    List<ResourceUnavailability> saveAll(List<ResourceUnavailability> unavailability);

    void deleteBySourceFlightId(int sourceFlightId);
}