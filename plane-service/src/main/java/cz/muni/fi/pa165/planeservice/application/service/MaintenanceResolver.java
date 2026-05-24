package cz.muni.fi.pa165.planeservice.application.service;

import cz.muni.fi.pa165.planeservice.domain.model.Plane;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneStatus;
import cz.muni.fi.pa165.planeservice.infrastructure.clock.SimulatedClock;
import cz.muni.fi.pa165.planeservice.infrastructure.persistence.PlaneJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class MaintenanceResolver {

    private static final Logger log = LoggerFactory.getLogger(MaintenanceResolver.class);

    private final PlaneJpaRepository planeJpaRepository;
    private final SimulatedClock clock;

    public MaintenanceResolver(PlaneJpaRepository planeJpaRepository, SimulatedClock clock) {
        this.planeJpaRepository = planeJpaRepository;
        this.clock = clock;
    }

    @Scheduled(fixedDelay = 5_000)
    @Transactional
    public void resolveExpiredMaintenance() {
        List<Plane> expired = planeJpaRepository
                .findByStatusAndMaintenanceUntilBefore(PlaneStatus.IN_MAINTENANCE, clock.now());

        for (Plane plane : expired) {
            Plane resolved = plane.withStatus(PlaneStatus.AVAILABLE, null);
            planeJpaRepository.save(resolved);
            log.info("Plane {} maintenance expired, set to AVAILABLE", plane.getId());
        }
    }
}
