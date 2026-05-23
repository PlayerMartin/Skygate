package cz.muni.fi.pa165.airportservice;

import cz.muni.fi.pa165.airportservice.application.messaging.AirportEventPublisher;
import cz.muni.fi.pa165.airportservice.domain.model.Airport;
import cz.muni.fi.pa165.airportservice.infrastructure.persistence.AirportJpaRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {"spring.jms.listener.auto-startup=false"})
@Transactional
@ActiveProfiles("test")
class AirportJpaRepositoryTest {

    @MockitoBean
    private AirportEventPublisher airportEventPublisher;

    @Autowired
    private AirportJpaRepository airportJpaRepository;

    @PersistenceContext
    private EntityManager em;

    private Airport brno;
    private Airport vienna;

    @BeforeEach
    void setUp() {
        em.createQuery("DELETE FROM AirportGate").executeUpdate();
        em.createQuery("DELETE FROM Airport").executeUpdate();
        em.flush();

        brno = new Airport(
                null,
                "Czech Republic",
                "Brno",
                "BRQ",
                ZoneId.of("Europe/Prague"),
                120,
                340
        );
        em.persist(brno);

        vienna = new Airport(
                null,
                "Austria",
                "Vienna",
                "VIE",
                ZoneId.of("Europe/Vienna"),
                180,
                310
        );
        em.persist(vienna);

        em.flush();
    }

    private Airport buildAirport() {
        return new Airport(
                null,
                "Slovakia",
                "Bratislava",
                "BTS",
                ZoneId.of("Europe/Bratislava"),
                210,
                290
        );
    }

    @Test
    void findAllByOrderByIdAsc_returnsAirportsOrderedById() {
        List<Airport> result = airportJpaRepository.findAllByOrderByIdAsc();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isLessThan(result.get(1).getId());
        assertThat(result.get(0).getAirportCode()).isEqualTo("BRQ");
        assertThat(result.get(1).getAirportCode()).isEqualTo("VIE");
    }

    @Test
    void findById_returnsAirport() {
        em.clear();

        Optional<Airport> result = airportJpaRepository.findById(brno.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getAirportCode()).isEqualTo("BRQ");
        assertThat(result.get().getCity()).isEqualTo("Brno");
    }

    @Test
    void save_persistsAirport() {
        Airport created = airportJpaRepository.save(buildAirport());

        assertThat(created.getId()).isNotNull();
        em.flush();
        assertThat(em.find(Airport.class, created.getId())).isNotNull();
    }

    @Test
    void save_updatesAirport() {
        brno.setCity("Brno-Turany");
        brno.setCountry("Czechia");

        Airport updated = airportJpaRepository.save(brno);

        em.flush();
        em.clear();

        Airport persisted = em.find(Airport.class, updated.getId());
        assertThat(persisted.getCity()).isEqualTo("Brno-Turany");
        assertThat(persisted.getCountry()).isEqualTo("Czechia");
    }

    @Test
    void deleteById_removesAirport() {
        airportJpaRepository.deleteById(brno.getId());

        em.flush();
        assertThat(airportJpaRepository.findById(brno.getId())).isEmpty();
    }

    @Test
    void existsByAirportCodeIgnoreCase_returnsTrueForExistingCode() {
        assertThat(airportJpaRepository.existsByAirportCodeIgnoreCase("brq")).isTrue();
        assertThat(airportJpaRepository.existsByAirportCodeIgnoreCase("xyz")).isFalse();
    }

    @Test
    void existsByAirportCodeIgnoreCaseAndIdNot_excludesMatchingId() {
        assertThat(airportJpaRepository.existsByAirportCodeIgnoreCaseAndIdNot("BRQ", brno.getId())).isFalse();
        assertThat(airportJpaRepository.existsByAirportCodeIgnoreCaseAndIdNot("BRQ", vienna.getId())).isTrue();
    }
}
