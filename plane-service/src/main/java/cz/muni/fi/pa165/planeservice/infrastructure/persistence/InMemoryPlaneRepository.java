package cz.muni.fi.pa165.planeservice.infrastructure.persistence;

import cz.muni.fi.pa165.planeservice.domain.model.Plane;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneStatus;
import cz.muni.fi.pa165.planeservice.domain.repository.PlaneRepository;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Repository
public class InMemoryPlaneRepository implements PlaneRepository {
    private final ConcurrentHashMap<Integer, Plane> planes = new ConcurrentHashMap<>();
    private final AtomicInteger nextId = new AtomicInteger();

    public InMemoryPlaneRepository() {
        seed();
    }

    @Override
    public Plane create(Plane plane) {
        Plane planeToStore = plane.getId() == null ? plane.withId(nextId.incrementAndGet()) : plane;
        Plane previous = planes.putIfAbsent(planeToStore.getId(), planeToStore);

        if (previous != null) {
            throw new IllegalArgumentException("Plane with id " + planeToStore.getId() + " already exists");
        }

        nextId.updateAndGet(current -> Math.max(current, planeToStore.getId()));
        return planeToStore;
    }

    @Override
    public Plane update(int id, Plane plane) {
        if (!planes.containsKey(id)) {
            throw new IllegalArgumentException("Plane with id " + id + " does not exist");
        }
        planes.put(id, plane);
        return plane;
    }

    @Override
    public void delete(int id) {
        planes.remove(id);
    }

    @Override
    public List<Plane> getAll() {
        return planes.values().stream()
                .sorted(Comparator.comparing(Plane::getId))
                .toList();
    }

    @Override
    public Optional<Plane> getById(int id) {
        return Optional.ofNullable(planes.get(id));
    }

    private void seed() {
        List<Plane> seedPlanes = List.of(
                new Plane(1, "Boeing 737-800", "Boeing", "737-800", 189, 5400, 840,
                        PlaneStatus.AVAILABLE, null),
                new Plane(2, "Airbus A320", "Airbus", "A320", 180, 6100, 830,
                        PlaneStatus.AVAILABLE, null),
                new Plane(3, "Airbus A380", "Airbus", "A380", 555, 15200, 900,
                        PlaneStatus.AVAILABLE, null),
                new Plane(4, "Embraer E175", "Embraer", "E175", 88, 3700, 830,
                        PlaneStatus.AVAILABLE, null),
                new Plane(5, "Cessna 172", "Cessna", "172", 4, 1300, 230,
                        PlaneStatus.AVAILABLE, null)
        );

        for (Plane plane : seedPlanes) {
            planes.put(plane.getId(), plane);
        }

        nextId.set(seedPlanes.stream()
                .map(Plane::getId)
                .max(Integer::compareTo)
                .orElse(0));
    }
}
