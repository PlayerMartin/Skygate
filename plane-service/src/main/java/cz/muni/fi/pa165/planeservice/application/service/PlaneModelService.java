package cz.muni.fi.pa165.planeservice.application.service;

import cz.muni.fi.pa165.planeservice.application.messaging.PlaneEventPublisher;
import cz.muni.fi.pa165.planeservice.domain.exception.PlaneModelNotFoundException;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneModel;
import cz.muni.fi.pa165.planeservice.domain.model.PublishedMessage;
import cz.muni.fi.pa165.planeservice.domain.repository.PlaneModelRepository;
import cz.muni.fi.pa165.planeservice.infrastructure.persistence.PublishedMessageJpaRepository;
import cz.muni.fi.pa165.shared.messaging.config.MessagingQueues;
import cz.muni.fi.pa165.shared.messaging.events.plane.PlaneModelEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class PlaneModelService {
    private final PlaneModelRepository planeModelRepository;
    private final PlaneEventPublisher eventPublisher;
    private final PublishedMessageJpaRepository messageRepository;

    public PlaneModelService(PlaneModelRepository planeModelRepository,
                             PlaneEventPublisher eventPublisher,
                             PublishedMessageJpaRepository messageRepository) {
        this.planeModelRepository = planeModelRepository;
        this.eventPublisher = eventPublisher;
        this.messageRepository = messageRepository;
    }

    @Transactional
    public PlaneModel create(PlaneModel model) {
        PlaneModel saved = planeModelRepository.create(model);
        publishEvent(saved, PlaneModelEvent.EventType.CREATED);
        return saved;
    }

    @Transactional
    public PlaneModel update(int id, PlaneModel model) {
        planeModelRepository.getById(id)
                .orElseThrow(() -> new PlaneModelNotFoundException(id));

        PlaneModel updated = new PlaneModel(
                id,
                model.getManufacturer(),
                model.getName(),
                model.getCapacity(),
                model.getRangeKm(),
                model.getSpeedKmh()
        );
        PlaneModel saved = planeModelRepository.update(updated);
        publishEvent(saved, PlaneModelEvent.EventType.UPDATED);
        return saved;
    }

    public void delete(int id) {
        planeModelRepository.getById(id)
                .orElseThrow(() -> new PlaneModelNotFoundException(id));
        planeModelRepository.delete(id);
    }

    public List<PlaneModel> getAll() {
        return planeModelRepository.getAll();
    }

    public PlaneModel getById(int id) {
        return planeModelRepository.getById(id)
                .orElseThrow(() -> new PlaneModelNotFoundException(id));
    }

    public List<PlaneModel> findByManufacturer(String manufacturer) {
        return planeModelRepository.findByManufacturer(manufacturer);
    }

    private void publishEvent(PlaneModel model, PlaneModelEvent.EventType eventType) {
        PlaneModelEvent event = new PlaneModelEvent(
                eventType,
                model.getId(),
                model.getManufacturer(),
                model.getName(),
                model.getCapacity(),
                model.getRangeKm(),
                model.getSpeedKmh()
        );

        messageRepository.save(new PublishedMessage(
                MessagingQueues.PLANE_EVENTS_QUEUE,
                "MODEL_" + eventType.name(),
                event.toString(),
                Instant.now()
        ));

        eventPublisher.publishModel(event);
    }
}
