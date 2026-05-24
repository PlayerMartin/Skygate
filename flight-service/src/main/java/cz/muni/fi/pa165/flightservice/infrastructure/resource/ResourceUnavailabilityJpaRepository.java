package cz.muni.fi.pa165.flightservice.infrastructure.resource;

import cz.muni.fi.pa165.flightservice.domain.model.ResourceType;
import cz.muni.fi.pa165.flightservice.domain.model.ResourceUnavailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface ResourceUnavailabilityJpaRepository extends JpaRepository<ResourceUnavailability, Integer> {
    @Query("SELECT u FROM ResourceUnavailability u " +
            "WHERE u.resourceType = :resourceType " +
            "AND u.resourceId = :resourceId " +
            "AND u.startsAt < :endsAt " +
            "AND u.endsAt > :startsAt " +
            "AND (:excludedFlightId IS NULL OR u.sourceFlightId IS NULL OR u.sourceFlightId <> :excludedFlightId)")
    List<ResourceUnavailability> findOverlapping(
            @Param("resourceType") ResourceType resourceType,
            @Param("resourceId") String resourceId,
            @Param("startsAt") Instant startsAt,
            @Param("endsAt") Instant endsAt,
            @Param("excludedFlightId") Integer excludedFlightId);

    void deleteBySourceFlightId(Integer sourceFlightId);
}