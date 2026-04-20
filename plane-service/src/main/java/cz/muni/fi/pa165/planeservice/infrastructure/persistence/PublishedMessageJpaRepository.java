package cz.muni.fi.pa165.planeservice.infrastructure.persistence;

import cz.muni.fi.pa165.planeservice.domain.model.PublishedMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PublishedMessageJpaRepository extends JpaRepository<PublishedMessage, Integer> {
    List<PublishedMessage> findAllByOrderByPublishedAtDesc();
}
