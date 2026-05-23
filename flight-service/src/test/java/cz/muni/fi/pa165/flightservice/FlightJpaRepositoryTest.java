package cz.muni.fi.pa165.flightservice;

import cz.muni.fi.pa165.flightservice.application.messaging.FlightEventPublisher;
import cz.muni.fi.pa165.flightservice.domain.model.Aircraft;
import cz.muni.fi.pa165.flightservice.domain.model.Airport;
import cz.muni.fi.pa165.flightservice.domain.model.Employee;
import cz.muni.fi.pa165.flightservice.domain.model.Flight;
import cz.muni.fi.pa165.flightservice.domain.model.Gate;
import cz.muni.fi.pa165.flightservice.domain.utils.SearchFilter;
import cz.muni.fi.pa165.shared.enums.employee.Role;
import cz.muni.fi.pa165.flightservice.infrastructure.flight.FlightJpaRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = { "spring.jms.listener.auto-startup=false" })
@Transactional
@ActiveProfiles("test")
class FlightJpaRepositoryTest {

    @MockitoBean
    private FlightEventPublisher eventPublisher;

    private static final Instant DEPARTURE = Instant.parse("2025-06-01T10:00:00Z");
    private static final Instant ARRIVAL = Instant.parse("2025-06-01T12:00:00Z");

    @Autowired
    private FlightJpaRepository flightJpaRepository;

    @PersistenceContext
    private EntityManager em;

    private Aircraft aircraft;
    private Airport origin;
    private Airport destination;
    private Employee captain;
    private Employee coPilot;
    private Employee crewMember;

    @BeforeEach
    void setUp() {
        em.createQuery("DELETE FROM Flight").executeUpdate();
        em.createQuery("DELETE FROM Gate").executeUpdate();
        em.createQuery("DELETE FROM Employee").executeUpdate();
        em.createQuery("DELETE FROM Airport").executeUpdate();
        em.createQuery("DELETE FROM Aircraft").executeUpdate();
        em.flush();

        aircraft = new Aircraft(1, 180, 5000, 800);
        em.persist(aircraft);

        origin = new Airport(0, 1, 0, 0);
        origin.addGate(new Gate(Objects.hash(1, "A12"), "A12", origin));
        origin.addGate(new Gate(Objects.hash(1, "B34"), "B34", origin));
        em.persist(origin);

        destination = new Airport(0, 2, 1000, 0);
        destination.addGate(new Gate(Objects.hash(2, "A12"), "A12", destination));
        destination.addGate(new Gate(Objects.hash(2, "B34"), "B34", destination));
        em.persist(destination);

        captain = new Employee(1, Role.PILOT);
        em.persist(captain);

        coPilot = new Employee(2, Role.PILOT);
        em.persist(coPilot);

        crewMember = new Employee(3, Role.FLIGHT_ATTENDANT);
        em.persist(crewMember);

        em.flush();
    }

    private Flight buildFlight() {
        return new Flight(origin, destination, "A12", "B34", DEPARTURE,
                aircraft, captain, coPilot, List.of(crewMember));
    }

    private SearchFilter filterWith(Integer aircraftId, Integer originId, Integer destId,
            Instant departure, Instant arrival) {
        SearchFilter f = new SearchFilter();
        f.setAircraftID(aircraftId);
        f.setOriginAirportID(originId);
        f.setDestinationAirportID(destId);
        f.setDepartureTime(departure);
        f.setArrivalTime(arrival);
        return f;
    }

    @Test
    void get_nullFilter_returnsAllFlights() {
        em.persist(buildFlight());
        em.persist(buildFlight());
        em.flush();

        assertThat(flightJpaRepository.get(null)).hasSize(2);
    }

    @Test
    void get_filterByAircraftId_returnsOnlyMatchingFlights() {
        em.persist(buildFlight());

        Aircraft other = new Aircraft(2, 150, 5000, 800);
        em.persist(other);

        Airport otherOrigin = new Airport(0, 3, 2000, 0);
        otherOrigin.addGate(new Gate(Objects.hash(3, "B5"), "B5", otherOrigin));
        otherOrigin.addGate(new Gate(Objects.hash(3, "C5"), "C5", otherOrigin));
        em.persist(otherOrigin);

        Flight otherFlight = new Flight(otherOrigin, destination, "B5", "B34", DEPARTURE,
                other, captain, coPilot, List.of(crewMember));
        em.persist(otherFlight);
        em.flush();

        List<Flight> result = flightJpaRepository.get(filterWith(aircraft.getForeignId(), null, null, null, null));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAircraft().getForeignId()).isEqualTo(aircraft.getForeignId());
    }

    @Test
    void get_byId_returnsFlight_withAllAssociationsLoaded() {
        Flight flight = buildFlight();
        em.persist(flight);
        em.flush();
        em.clear();

        Optional<Flight> result = flightJpaRepository.get(flight.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getCabinCrew()).hasSize(1);
    }

    @Test
    void create_persistsFlight() {
        Flight created = flightJpaRepository.create(buildFlight());

        assertThat(created.getId()).isNotNull();
        em.flush();
        assertThat(em.find(Flight.class, created.getId())).isNotNull();
    }

    @Test
    void update_persistsChanges() {
        Flight created = flightJpaRepository.create(buildFlight());
        Airport newDest = new Airport(0, 4, 3000, 0);
        newDest.addGate(new Gate(Objects.hash(4, "B34"), "B34", newDest));
        em.persist(newDest);
        em.flush();

        created.setDestination(newDest, "B34");
        Flight updated = flightJpaRepository.update(created);

        assertThat(updated.getDestination().getForeignId()).isEqualTo(4);
    }

    @Test
    void delete_returnsTrue_andRemovesFlight() {
        Flight created = flightJpaRepository.create(buildFlight());
        boolean result = flightJpaRepository.delete(created.getId());

        assertThat(result).isTrue();
        em.flush();
        assertThat(flightJpaRepository.get(created.getId())).isEmpty();
    }

    @Test
    void delete_returnsFalse_whenNotFound() {
        assertThat(flightJpaRepository.delete(9999)).isFalse();
    }
}
