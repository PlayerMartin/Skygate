package cz.muni.fi.pa165.planeservice.application.service;

import cz.muni.fi.pa165.planeservice.domain.exception.PlaneModelNotFoundException;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneModel;
import cz.muni.fi.pa165.planeservice.domain.repository.PlaneModelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PlaneModelService {
    private final PlaneModelRepository planeModelRepository;

    public PlaneModelService(PlaneModelRepository planeModelRepository) {
        this.planeModelRepository = planeModelRepository;
    }

    @Transactional
    public PlaneModel create(PlaneModel model) {
        return planeModelRepository.create(model);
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
        return planeModelRepository.update(updated);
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
}
