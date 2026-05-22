package cz.muni.fi.pa165.planeservice.infrastructure.persistence;

import cz.muni.fi.pa165.planeservice.application.messaging.PlaneEventPublisher;
import cz.muni.fi.pa165.planeservice.domain.model.Plane;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneModel;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneStatus;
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
class PlaneJpaRepositoryTest {

    @MockitoBean
    private PlaneEventPublisher planeEventPublisher;

    @Autowired
    private PlaneJpaRepository planeJpaRepository;

    @PersistenceContext
    private EntityManager em;

    private PlaneModel boeing;

    @BeforeEach
    void setUp() {
        em.createQuery("DELETE FROM Plane").executeUpdate();
        em.createQuery("DELETE FROM PlaneModel").executeUpdate();
        em.flush();

        boeing = new PlaneModel(null, "Boeing", "737-800", 189, 5400, 840);
        em.persist(boeing);
        em.flush();
    }

    private Plane buildPlane(String registrationCode) {
        return new Plane(null, registrationCode, boeing, PlaneStatus.AVAILABLE, null);
    }

    @Test
    void create_persistsPlane() {
        Plane saved = planeJpaRepository.save(buildPlane("OK-ABC"));
        em.flush();

        assertThat(saved.getId()).isNotNull();
        assertThat(em.find(Plane.class, saved.getId())).isNotNull();
    }

    @Test
    void findById_returnsPlane() {
        Plane saved = planeJpaRepository.save(buildPlane("OK-ABC"));
        em.flush();
        em.clear();

        Optional<Plane> result = planeJpaRepository.findById(saved.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getRegistrationCode()).isEqualTo("OK-ABC");
        assertThat(result.get().getModel().getName()).isEqualTo("737-800");
    }

    @Test
    void findAllByOrderByIdAsc_returnsOrderedList() {
        planeJpaRepository.save(buildPlane("OK-ZZZ"));
        planeJpaRepository.save(buildPlane("OK-AAA"));
        em.flush();

        List<Plane> result = planeJpaRepository.findAllByOrderByIdAsc();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isLessThan(result.get(1).getId());
    }

    @Test
    void update_persistsChanges() {
        Plane saved = planeJpaRepository.save(buildPlane("OK-OLD"));
        em.flush();

        PlaneModel airbus = new PlaneModel(null, "Airbus", "A320", 180, 6100, 830);
        em.persist(airbus);
        em.flush();

        Plane updated = new Plane(saved.getId(), "OK-OLD", airbus, saved.getStatus(), saved.getMaintenanceUntil());
        Plane result = planeJpaRepository.save(updated);
        em.flush();

        assertThat(result.getModel().getName()).isEqualTo("A320");
    }

    @Test
    void deleteById_removesPlane() {
        Plane saved = planeJpaRepository.save(buildPlane("OK-DEL"));
        em.flush();

        planeJpaRepository.deleteById(saved.getId());
        em.flush();

        assertThat(planeJpaRepository.findById(saved.getId())).isEmpty();
    }
}
