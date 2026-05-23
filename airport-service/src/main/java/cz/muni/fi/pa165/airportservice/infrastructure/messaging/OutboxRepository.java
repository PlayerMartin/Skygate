package cz.muni.fi.pa165.airportservice.infrastructure.messaging;

import cz.muni.fi.pa165.airportservice.domain.model.messaging.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface OutboxRepository extends JpaRepository<OutboxEvent, UUID> {
    List<OutboxEvent> findTop20ByPublishedAtIsNullOrderByCreatedAtAsc();
}
