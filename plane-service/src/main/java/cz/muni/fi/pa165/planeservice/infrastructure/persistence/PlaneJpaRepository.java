package cz.muni.fi.pa165.planeservice.infrastructure.persistence;

import cz.muni.fi.pa165.planeservice.domain.model.Plane;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface PlaneJpaRepository extends JpaRepository<Plane, Integer> {
    List<Plane> findAllByOrderByIdAsc();

    List<Plane> findByStatusAndMaintenanceUntilBefore(PlaneStatus status, Instant cutoff);
}
