package cz.muni.fi.pa165.flightservice.infrastructure.resource;

import cz.muni.fi.pa165.flightservice.domain.model.ResourceType;
import cz.muni.fi.pa165.flightservice.domain.model.ResourceUnavailability;
import cz.muni.fi.pa165.flightservice.domain.repository.ResourceUnavailabilityRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public class DefaultResourceUnavailabilityRepository implements ResourceUnavailabilityRepository {
    private final ResourceUnavailabilityJpaRepository resourceUnavailabilityJpaRepository;

    public DefaultResourceUnavailabilityRepository(ResourceUnavailabilityJpaRepository resourceUnavailabilityJpaRepository) {
        this.resourceUnavailabilityJpaRepository = resourceUnavailabilityJpaRepository;
    }

    @Override
    public List<ResourceUnavailability> findOverlapping(
            ResourceType resourceType,
            String resourceId,
            Instant startsAt,
            Instant endsAt,
            Integer excludedFlightId) {
        return resourceUnavailabilityJpaRepository.findOverlapping(
                resourceType,
                resourceId,
                startsAt,
                endsAt,
                excludedFlightId);
    }

    @Override
    public List<ResourceUnavailability> saveAll(List<ResourceUnavailability> unavailability) {
        return resourceUnavailabilityJpaRepository.saveAll(unavailability);
    }

    @Override
    public void deleteBySourceFlightId(int sourceFlightId) {
        resourceUnavailabilityJpaRepository.deleteBySourceFlightId(sourceFlightId);
    }
}