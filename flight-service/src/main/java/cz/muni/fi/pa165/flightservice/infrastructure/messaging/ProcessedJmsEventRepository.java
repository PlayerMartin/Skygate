package cz.muni.fi.pa165.flightservice.infrastructure.messaging;

import cz.muni.fi.pa165.flightservice.domain.model.messaging.ProcessedJmsEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedJmsEventRepository extends JpaRepository<ProcessedJmsEvent, String> {
}
