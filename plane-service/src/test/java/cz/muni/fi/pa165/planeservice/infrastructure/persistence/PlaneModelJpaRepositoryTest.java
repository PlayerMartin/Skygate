package cz.muni.fi.pa165.planeservice.infrastructure.persistence;

import cz.muni.fi.pa165.planeservice.application.messaging.PlaneEventPublisher;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneModel;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {"spring.jms.listener.auto-startup=false"})
@Transactional
@ActiveProfiles("test")
class PlaneModelJpaRepositoryTest {

    @MockitoBean
    private PlaneEventPublisher planeEventPublisher;

    @Autowired
    private PlaneModelJpaRepository planeModelJpaRepository;

    @PersistenceContext
    private EntityManager em;

    @BeforeEach
    void setUp() {
        em.createQuery("DELETE FROM Plane").executeUpdate();
        em.createQuery("DELETE FROM PlaneModel").executeUpdate();
        em.flush();
    }

    private PlaneModel buildModel(String manufacturer, String name) {
        return new PlaneModel(null, manufacturer, name, 180, 5400, 840);
    }

    @Test
    void create_persistsModel() {
        PlaneModel saved = planeModelJpaRepository.save(buildModel("Boeing", "737-800"));
        em.flush();

        assertThat(saved.getId()).isNotNull();
        assertThat(em.find(PlaneModel.class, saved.getId())).isNotNull();
    }

    @Test
    void findById_returnsModel() {
        PlaneModel saved = planeModelJpaRepository.save(buildModel("Airbus", "A320"));
        em.flush();
        em.clear();

        Optional<PlaneModel> result = planeModelJpaRepository.findById(saved.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getManufacturer()).isEqualTo("Airbus");
        assertThat(result.get().getName()).isEqualTo("A320");
    }

    @Test
    void findAllByOrderByIdAsc_returnsOrderedList() {
        planeModelJpaRepository.save(buildModel("Embraer", "E175"));
        planeModelJpaRepository.save(buildModel("Boeing", "787"));
        em.flush();

        List<PlaneModel> result = planeModelJpaRepository.findAllByOrderByIdAsc();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isLessThan(result.get(1).getId());
    }

    @Test
    void update_persistsChanges() {
        PlaneModel saved = planeModelJpaRepository.save(buildModel("Boeing", "737-800"));
        em.flush();

        PlaneModel updated = new PlaneModel(saved.getId(), "Boeing", "737 MAX 8", 200, 6500, 840);
        PlaneModel result = planeModelJpaRepository.save(updated);
        em.flush();

        assertThat(result.getName()).isEqualTo("737 MAX 8");
        assertThat(result.getCapacity()).isEqualTo(200);
    }

    @Test
    void deleteById_removesModel() {
        PlaneModel saved = planeModelJpaRepository.save(buildModel("Cessna", "172"));
        em.flush();

        planeModelJpaRepository.deleteById(saved.getId());
        em.flush();

        assertThat(planeModelJpaRepository.findById(saved.getId())).isEmpty();
    }

    @Test
    void findByManufacturerIgnoreCase_returnsMatchingModels() {
        planeModelJpaRepository.save(buildModel("Boeing", "737-800"));
        planeModelJpaRepository.save(buildModel("Boeing", "787"));
        planeModelJpaRepository.save(buildModel("Airbus", "A320"));
        em.flush();

        List<PlaneModel> result = planeModelJpaRepository.findByManufacturerIgnoreCase("boeing");

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(m -> m.getManufacturer().equals("Boeing"));
    }

    @Test
    void findByManufacturerIgnoreCase_returnsEmptyForNoMatch() {
        planeModelJpaRepository.save(buildModel("Boeing", "737-800"));
        em.flush();

        List<PlaneModel> result = planeModelJpaRepository.findByManufacturerIgnoreCase("Embraer");

        assertThat(result).isEmpty();
    }
}
