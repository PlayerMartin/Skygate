package cz.muni.fi.pa165.employeeservice.infrastructure.messaging;

import cz.muni.fi.pa165.employeeservice.domain.model.messaging.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface OutboxRepository extends JpaRepository<OutboxEvent, UUID> {
    List<OutboxEvent> findTop20ByPublishedAtIsNullOrderByCreatedAtAsc();
}
