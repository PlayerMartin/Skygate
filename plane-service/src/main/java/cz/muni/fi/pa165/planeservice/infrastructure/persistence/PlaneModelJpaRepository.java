package cz.muni.fi.pa165.planeservice.infrastructure.persistence;

import cz.muni.fi.pa165.planeservice.domain.model.PlaneModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlaneModelJpaRepository extends JpaRepository<PlaneModel, Integer> {
    List<PlaneModel> findAllByOrderByIdAsc();

    List<PlaneModel> findByManufacturerIgnoreCase(String manufacturer);
}
