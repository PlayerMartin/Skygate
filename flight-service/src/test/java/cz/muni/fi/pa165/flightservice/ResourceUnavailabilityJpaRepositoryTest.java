package cz.muni.fi.pa165.flightservice;

import cz.muni.fi.pa165.flightservice.domain.model.ResourceType;
import cz.muni.fi.pa165.flightservice.domain.model.ResourceUnavailability;
import cz.muni.fi.pa165.flightservice.domain.model.ResourceUnavailabilityReason;
import cz.muni.fi.pa165.flightservice.infrastructure.resource.ResourceUnavailabilityJpaRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {"spring.jms.listener.auto-startup=false"})
@Transactional
@ActiveProfiles("test")
class ResourceUnavailabilityJpaRepositoryTest {
    private static final Instant START = Instant.parse("2026-06-01T10:00:00Z");
    private static final Instant END = Instant.parse("2026-06-01T12:00:00Z");

    @Autowired
    private ResourceUnavailabilityJpaRepository repository;

    @PersistenceContext
    private EntityManager em;

    @BeforeEach
    void setUp() {
        em.createQuery("DELETE FROM ResourceUnavailability").executeUpdate();
        em.flush();
    }

    @Test
    void findOverlapping_sameResourceAndOverlappingInterval_returnsReservation() {
        ResourceUnavailability row = repository.save(new ResourceUnavailability(
                ResourceType.EMPLOYEE,
                "101",
                START,
                END,
                ResourceUnavailabilityReason.MANDATORY_REST,
                1));

        List<ResourceUnavailability> result = repository.findOverlapping(
                ResourceType.EMPLOYEE,
                "101",
                START.plusSeconds(60),
                END.plusSeconds(60),
                null);

        assertThat(result).containsExactly(row);
    }

    @Test
    void findOverlapping_adjacentInterval_returnsEmpty() {
        repository.save(new ResourceUnavailability(
                ResourceType.EMPLOYEE,
                "101",
                START,
                END,
                ResourceUnavailabilityReason.FLIGHT,
                1));

        List<ResourceUnavailability> result = repository.findOverlapping(
                ResourceType.EMPLOYEE,
                "101",
                END,
                END.plusSeconds(3600),
                null);

        assertThat(result).isEmpty();
    }

    @Test
    void findOverlapping_differentResource_returnsEmpty() {
        repository.save(new ResourceUnavailability(
                ResourceType.EMPLOYEE,
                "101",
                START,
                END,
                ResourceUnavailabilityReason.FLIGHT,
                1));

        List<ResourceUnavailability> result = repository.findOverlapping(
                ResourceType.EMPLOYEE,
                "102",
                START.plusSeconds(60),
                END.minusSeconds(60),
                null);

        assertThat(result).isEmpty();
    }

    @Test
    void findOverlapping_excludedFlightId_ignoresRowsFromSameFlight() {
        repository.save(new ResourceUnavailability(
                ResourceType.EMPLOYEE,
                "101",
                START,
                END,
                ResourceUnavailabilityReason.FLIGHT,
                42));

        List<ResourceUnavailability> result = repository.findOverlapping(
                ResourceType.EMPLOYEE,
                "101",
                START.plusSeconds(60),
                END.minusSeconds(60),
                42);

        assertThat(result).isEmpty();
    }

    @Test
    void deleteBySourceFlightId_removesOnlyMatchingRows() {
        repository.save(new ResourceUnavailability(
                ResourceType.EMPLOYEE,
                "101",
                START,
                END,
                ResourceUnavailabilityReason.FLIGHT,
                42));
        ResourceUnavailability other = repository.save(new ResourceUnavailability(
                ResourceType.EMPLOYEE,
                "102",
                START,
                END,
                ResourceUnavailabilityReason.FLIGHT,
                99));

        repository.deleteBySourceFlightId(42);
        em.flush();

        assertThat(repository.findAll()).containsExactly(other);
    }
}