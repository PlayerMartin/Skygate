package cz.muni.fi.pa165.flightservice.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Objects;

@Entity
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@Table(
        name = "resource_unavailability",
        indexes = {
                @Index(name = "idx_resource_unavailability_lookup", columnList = "resource_type, resource_id, starts_at, ends_at"),
                @Index(name = "idx_resource_unavailability_flight", columnList = "source_flight_id")
        }
)
public class ResourceUnavailability {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Enumerated(EnumType.STRING)
    @Column(name = "resource_type", nullable = false, length = 32)
    private ResourceType resourceType;

    @Column(name = "resource_id", nullable = false, length = 128)
    private String resourceId;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(name = "ends_at", nullable = false)
    private Instant endsAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ResourceUnavailabilityReason reason;

    @Column(name = "source_flight_id")
    private Integer sourceFlightId;

    public ResourceUnavailability(
            ResourceType resourceType,
            String resourceId,
            Instant startsAt,
            Instant endsAt,
            ResourceUnavailabilityReason reason,
            Integer sourceFlightId) {
        this.resourceType = Objects.requireNonNull(resourceType, "resourceType must not be null");
        this.resourceId = requireText(resourceId, "resourceId");
        this.startsAt = Objects.requireNonNull(startsAt, "startsAt must not be null");
        this.endsAt = Objects.requireNonNull(endsAt, "endsAt must not be null");
        this.reason = Objects.requireNonNull(reason, "reason must not be null");
        this.sourceFlightId = sourceFlightId;

        if (!startsAt.isBefore(endsAt)) {
            throw new IllegalArgumentException("startsAt must be before endsAt");
        }
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }
}